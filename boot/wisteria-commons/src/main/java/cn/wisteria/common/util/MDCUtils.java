package cn.wisteria.common.util;

import cn.wisteria.common.constant.ServletRequestConstant;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.MDC;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Callable;

public class MDCUtils {

    public static final String TRACE_ID = ServletRequestConstant.TRACE_ID;
    public static final String SPAN_ID = ServletRequestConstant.SPAN_ID;
    public static final String TENANT_ID = ServletRequestConstant.TENANT_ID;

    private MDCUtils() {
    }

    /**
     * 放入 MDC 值
     */
    public static void putMdc(String key, String value) {
        if (StringUtils.isNotBlank(key) && StringUtils.isNotBlank(value)) {
            MDC.put(key, value);
        }
    }

    /**
     * 清除所有 MDC
     */
    public static void clearMdc() {
        MDC.remove(TRACE_ID);
        MDC.remove(SPAN_ID);
        MDC.remove(TENANT_ID);
    }

    /**
     * 初始化 MDC 上下文
     */
    public static void initMDC() {
        clearMdc();
        putMdc(TRACE_ID, generateTraceId());
        putMdc(SPAN_ID, generateSpanId());
    }

    /**
     * 获取 MDC 值
     */
    public static String get(String key) {
        return MDC.get(key);
    }

    /**
     * 获取 Trace ID
     */
    public static String getTraceId() {
        return get(TRACE_ID);
    }

    public static String getSpanId() {
        return get(SPAN_ID);
    }

    /**
     * 移除 MDC 值
     */
    public static void remove(String key) {
        MDC.remove(key);
    }

    /**
     * 生成 Trace ID
     */
    public static String generateTraceId() {
         return UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * 生成 Span ID
     */
    public static String generateSpanId() {
        return Long.toString(SnowFlakeId.nextSnowId());
    }

    /**
     * 从 HTTP 请求初始化 MDC
     */
    /*public static void initFromRequest(HttpServletRequest request) {
        clearMdc();
        // 从请求头获取 Trace ID（如果存在）
        String traceId = request.getHeader(ServletRequestConstant.X_TRACE_ID);
        if (StringUtils.isNotBlank(traceId)) {
            putMdc(TRACE_ID, traceId);
        } else {
            putMdc(TRACE_ID, generateTraceId());
        }
        // 从请求头获取 Span ID（如果存在）
        String spanId = request.getHeader(ServletRequestConstant.X_SPAN_ID);
        if (StringUtils.isNotBlank(spanId)) {
            putMdc(SPAN_ID, spanId);
        } else {
            putMdc(SPAN_ID, generateSpanId());
        }
        // 从请求头获取 Span ID（如果存在）
        String tenantId = request.getHeader(ServletRequestConstant.X_TENANT_ID);
        if (StringUtils.isNotBlank(tenantId)) {
            putMdc(TENANT_ID, tenantId);
        }
    }*/

    /*public static void initFromHeaders(HttpHeaders headers) {
        clearMdc();
        // 从请求头获取 Trace ID（如果存在）
        String traceId = headers.getFirst(ServletRequestConstant.X_TRACE_ID);
        if (StringUtils.isNotBlank(traceId)) {
            putMdc(TRACE_ID, traceId);
        } else {
            putMdc(TRACE_ID, generateTraceId());
        }
        // 从请求头获取 Span ID（如果存在）
        String spanId = headers.getFirst(ServletRequestConstant.X_SPAN_ID);
        if (StringUtils.isNotBlank(spanId)) {
            putMdc(SPAN_ID, spanId);
        } else {
            putMdc(SPAN_ID, generateSpanId());
        }
        // 从请求头获取 Span ID（如果存在）
        String tenantId = headers.getFirst(ServletRequestConstant.X_TENANT_ID);
        if (StringUtils.isNotBlank(tenantId)) {
            putMdc(TENANT_ID, tenantId);
        }
    }*/

    /**
     * 获取当前 MDC 上下文快照
     */
    public static Map<String, String> getCopyOfContextMap() {
        return MDC.getCopyOfContextMap();
    }

    /**
     * 设置 MDC 上下文
     */
    public static void setContextMap(Map<String, String> contextMap) {
        MDC.setContextMap(contextMap);
    }

    /**
     * 使用 MDC 上下文执行 Runnable
     */
    public static Runnable wrapRunnable(final Runnable runnable) {
        final Map<String, String> context = getCopyOfContextMap();
        final Map<String, String> previous = getCopyOfContextMap();
        return () -> {
            setContextMap(context);
            try {
                runnable.run();
            } finally {
                setContextMap(previous);
            }
        };
    }

    /**
     * 使用 MDC 上下文执行 Callable
     */
    public static <T> Callable<T> wrapCallable(Callable<T> callable) {
        Map<String, String> context = getCopyOfContextMap();
        return () -> {
            Map<String, String> previous = getCopyOfContextMap();
            setContextMap(context);
            try {
                return callable.call();
            } finally {
                setContextMap(previous);
            }
        };
    }

}
