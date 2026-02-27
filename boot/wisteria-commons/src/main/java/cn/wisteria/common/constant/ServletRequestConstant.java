package cn.wisteria.common.constant;

public class ServletRequestConstant {

    private ServletRequestConstant() {
    }

    public static final String X_TRACE_ID = "X-Trace-Id";

    public static final String X_SPAN_ID = "X-Span-Id";

    public static final String X_TENANT_ID = "X-Tenant-Id";

    public static final String REQUEST_START_TIME = "startTime";

    /* === MDC === */
    public static final String TRACE_ID = "traceId";

    public static final String SPAN_ID = "spanId";

    public static final String TENANT_ID = "tenantId";

}
