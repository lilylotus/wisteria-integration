package cn.wisteria.boot.filter;

import cn.wisteria.common.constant.ServletRequestConstant;
import cn.wisteria.common.dto.HttpRequestContextHolder;
import cn.wisteria.common.util.MDCUtils;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;

import java.io.IOException;
import java.util.Enumeration;

@WebFilter(filterName = "HttpServletRequestFilter", urlPatterns = "/*")
public class HttpServletRequestFilter implements Filter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(HttpServletRequestFilter.class);

    @Override
    public int getOrder() {
        return FilterOrderConstant.SERVLET_REQUEST.getOrder();
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        Filter.super.init(filterConfig);
    }

    public void initFromRequest(HttpServletRequest request) {
        MDCUtils.clearMdc();
        // 从请求头获取 Trace ID（如果存在）
        String traceId = request.getHeader(ServletRequestConstant.X_TRACE_ID);
        if (StringUtils.isNotBlank(traceId)) {
            MDCUtils.putMdc(MDCUtils.TRACE_ID, traceId);
        } else {
            MDCUtils.putMdc(MDCUtils.TRACE_ID, MDCUtils.generateTraceId());
        }
        // 从请求头获取 Span ID（如果存在）
        String spanId = request.getHeader(ServletRequestConstant.X_SPAN_ID);
        if (StringUtils.isNotBlank(spanId)) {
            MDCUtils.putMdc(MDCUtils.SPAN_ID, spanId);
        } else {
            MDCUtils.putMdc(MDCUtils.SPAN_ID, MDCUtils.generateSpanId());
        }
        // 从请求头获取 Span ID（如果存在）
        String tenantId = request.getHeader(ServletRequestConstant.X_TENANT_ID);
        if (StringUtils.isNotBlank(tenantId)) {
            MDCUtils.putMdc(MDCUtils.TENANT_ID, tenantId);
        }
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest httpServletRequest = (HttpServletRequest) request;
        HttpServletResponse httpServletResponse = (HttpServletResponse) response;
        // 初始化 MDC
        initFromRequest(httpServletRequest);
        // 添加响应头
        final String traceId = MDCUtils.getTraceId();
        final String spanId = MDCUtils.getSpanId();
        httpServletResponse.setHeader(ServletRequestConstant.X_TRACE_ID, traceId);
        httpServletResponse.setHeader(ServletRequestConstant.X_SPAN_ID, spanId);

        HttpRequestContextHolder contextHolder = HttpRequestContextHolder.initContextHolder();

        // /test/ok
        String requestUri = httpServletRequest.getRequestURI();
        String remoteHost = httpServletRequest.getRemoteHost();
        int remotePort = httpServletRequest.getRemotePort();
        // http://127.0.0.1:51000/test/ok
        // String url = httpServletRequest.getRequestURL().toString();
        String method = httpServletRequest.getMethod();
        log.info("request [{}:{}] start, host [{}:{}]", method, requestUri, remoteHost, remotePort);

        contextHolder.init(requestUri, method, traceId, spanId);

        StringBuilder sb = new StringBuilder(128);
        Enumeration<String> headerNames = httpServletRequest.getHeaderNames();
        while (headerNames.hasMoreElements()) {
            String key = headerNames.nextElement();
            String v = httpServletRequest.getHeader(key);
            contextHolder.addHeader(key, v);
            sb.append("[").append(key).append("=").append(v).append("]");
        }
        log.info("header {}", sb);
        sb = new StringBuilder(128);
        Enumeration<String> parameterNames = httpServletRequest.getParameterNames();
        while (parameterNames.hasMoreElements()) {
            String key = parameterNames.nextElement();
            String v = httpServletRequest.getParameter(key);
            contextHolder.addParameter(key, v);
            sb.append("[").append(key).append("=").append(v).append("]");
        }
        log.info("parameter {}", sb);
        sb = new StringBuilder(128);
        Cookie[] cookies = httpServletRequest.getCookies();
        if (null != cookies) {
            for (Cookie k : cookies) {
                contextHolder.addCookie(k.getName(), k.getValue());
                sb.append("[").append(k.getName()).append("=").append(k.getValue()).append("]");
            }
        }
        log.info("cookie {}", sb);
        long start = System.currentTimeMillis();
        contextHolder.setStartMillis(start);
        try {
            chain.doFilter(request, response);
        } finally {
            long duration = System.currentTimeMillis() - start;
            contextHolder.setDuration(duration);
            log.info("request [{}:{}] duration [{}]ms", method, requestUri, duration);
            MDCUtils.clearMdc();
            HttpRequestContextHolder.remove();
        }
    }

    @Override
    public void destroy() {
        Filter.super.destroy();
    }

}
