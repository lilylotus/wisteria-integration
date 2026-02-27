package cn.wisteria.boot.feign;

import cn.wisteria.common.constant.ServletRequestConstant;
import cn.wisteria.common.util.MDCUtils;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class OpenFeignMetricsInterceptor implements RequestInterceptor {

    private static final Logger log = LoggerFactory.getLogger(OpenFeignMetricsInterceptor.class);

    @Override
    public void apply(RequestTemplate request) {
        String key = request.method() + ":" + request.path();
        long start = System.currentTimeMillis();
        log.info("feign [{}] start", key);
        String traceId = MDCUtils.getTraceId();
        String spanId = MDCUtils.getSpanId();
        if (null != traceId) {
            request.header(ServletRequestConstant.X_TRACE_ID, traceId);
        }
        if (null != spanId) {
            request.header(ServletRequestConstant.X_SPAN_ID, spanId);
        }
        OpenFeignMetricsThreadLocal.setRecordTime(key, start);
    }

}
