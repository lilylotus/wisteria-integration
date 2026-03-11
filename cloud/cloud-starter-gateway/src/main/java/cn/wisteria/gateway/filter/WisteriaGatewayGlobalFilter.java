package cn.wisteria.gateway.filter;

import cn.wisteria.common.constant.ServletRequestConstant;
import cn.wisteria.common.dto.HttpRequestContextHolder;
import cn.wisteria.common.util.MDCUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.cloud.gateway.config.conditional.ConditionalOnEnabledGlobalFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpCookie;
import org.springframework.http.HttpHeaders;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
@ConditionalOnEnabledGlobalFilter(WisteriaGatewayGlobalFilter.class)
public class WisteriaGatewayGlobalFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(WisteriaGatewayGlobalFilter.class);

    public void initFromHeaders(HttpHeaders headers) {
        MDCUtils.clearMdc();
        // 从请求头获取 Trace ID（如果存在）
        String traceId = headers.getFirst(ServletRequestConstant.X_TRACE_ID);
        if (StringUtils.hasText(traceId)) {
            MDCUtils.putMdc(MDCUtils.TRACE_ID, traceId);
        } else {
            MDCUtils.putMdc(MDCUtils.TRACE_ID, MDCUtils.generateTraceId());
        }
        // 从请求头获取 Span ID（如果存在）
        String spanId = headers.getFirst(ServletRequestConstant.X_SPAN_ID);
        if (StringUtils.hasText(spanId)) {
            MDCUtils.putMdc(MDCUtils.SPAN_ID, spanId);
        } else {
            MDCUtils.putMdc(MDCUtils.SPAN_ID, MDCUtils.generateSpanId());
        }
        // 从请求头获取 Span ID（如果存在）
        String tenantId = headers.getFirst(ServletRequestConstant.X_TENANT_ID);
        if (StringUtils.hasText(tenantId)) {
            MDCUtils.putMdc(MDCUtils.TENANT_ID, tenantId);
        }
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        final ServerHttpRequest request = exchange.getRequest();
        final ServerHttpResponse response = exchange.getResponse();
        // 初始化 MDC
        initFromHeaders(request.getHeaders());
        // 添加响应头
        final String traceId = MDCUtils.getTraceId();
        final String spanId = MDCUtils.getSpanId();
        response.getHeaders().add(ServletRequestConstant.X_TRACE_ID, traceId);
        response.getHeaders().add(ServletRequestConstant.X_SPAN_ID, spanId);
        HttpRequestContextHolder contextHolder = HttpRequestContextHolder.initContextHolder();

        String requestUri = request.getPath().toString();
        String method = request.getMethod().toString();
        final long start = System.currentTimeMillis();
        log.info("request [{}:{}] start", method, requestUri);
        contextHolder.init(requestUri, method, traceId, spanId);
        contextHolder.setStartMillis(start);

        final Map<String, Object> requestAttributes = exchange.getAttributes();
        requestAttributes.put(ServletRequestConstant.REQUEST_START_TIME, start);
        requestAttributes.put(ServletRequestConstant.X_TRACE_ID, traceId);
        requestAttributes.put(ServletRequestConstant.X_SPAN_ID, spanId);

        StringBuilder sb = new StringBuilder(128);
        HttpHeaders headers = request.getHeaders();
        Set<String> headerKeys = headers.keySet();

        for (String key : headerKeys) {
            String v = headers.getFirst(key);
            contextHolder.addHeader(key, v);
            sb.append("[").append(key).append("=").append(v).append("]");
        }
        log.info("header {}", sb);
        sb = new StringBuilder(128);
        MultiValueMap<String, String> queryParams = request.getQueryParams();
        for (Map.Entry<String, List<String>> et : queryParams.entrySet()) {
            String key = et.getKey();
            List<String> valueList = et.getValue();
            String v = (null == valueList || valueList.isEmpty()) ? "" : valueList.get(0);
            contextHolder.addParameter(key, v);
            sb.append("[").append(key).append("=").append(v).append("]");
        }
        log.info("parameter {}", sb);
        sb = new StringBuilder(128);
        MultiValueMap<String, HttpCookie> cookies = request.getCookies();
        for (Map.Entry<String, List<HttpCookie>> et : cookies.entrySet()) {
            String key = et.getKey();
            List<HttpCookie> valueList = et.getValue();
            if (null != valueList && !valueList.isEmpty()) {
                HttpCookie ck = valueList.get(0);
                contextHolder.addCookie(ck.getName(), ck.getValue());
                sb.append("[").append(ck.getName()).append("=").append(ck.getValue()).append("]");
            }
        }
        log.info("cookie {}", sb);

        try {
            return chain.filter(exchange);
        } finally {
            log.info("request [{}:{}] end, duration [{}]ms", method, requestUri, (System.currentTimeMillis() - start));
            MDC.clear();
            HttpRequestContextHolder.remove();
        }

    }

    @Override
    public int getOrder() {
        // 先进后出
        return Ordered.HIGHEST_PRECEDENCE;
    }

}
