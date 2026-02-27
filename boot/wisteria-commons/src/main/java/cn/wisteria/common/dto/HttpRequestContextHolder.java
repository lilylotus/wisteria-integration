package cn.wisteria.common.dto;

import java.util.HashMap;
import java.util.Map;

/**
 * 请求上下文参数容器
 */
public class HttpRequestContextHolder {

    private static final ThreadLocal<HttpRequestContextHolder> CONTEXT_HOLDER = new ThreadLocal<>();

    private String uri;

    private String method;

    private Map<String, String> headers = new HashMap<>(8);

    private Map<String, String> parameters = new HashMap<>(8);

    private Map<String, String> cookies = new HashMap<>(8);

    private String traceId;

    private String spanId;

    private long startMillis;

    private long duration;

    public static HttpRequestContextHolder getContextHolder() {
        HttpRequestContextHolder holder = CONTEXT_HOLDER.get();
        if (null == holder) {
            holder = new HttpRequestContextHolder();
            CONTEXT_HOLDER.set(holder);
        }
        return holder;
    }

    public static HttpRequestContextHolder initContextHolder() {
        CONTEXT_HOLDER.remove();
        HttpRequestContextHolder holder = new HttpRequestContextHolder();
        CONTEXT_HOLDER.set(holder);
        return holder;
    }

    public static void remove() {
        CONTEXT_HOLDER.remove();
    }

    public void init(String uri, String method, String traceId, String spanId) {
        this.uri = uri;
        this.method = method;
        this.traceId = traceId;
        this.spanId = spanId;
    }

    public void addHeader(String key, String value) {
        headers.put(key, value);
    }

    public void addParameter(String key, String value) {
        parameters.put(key, value);
    }

    public void addCookie(String key, String value) {
        cookies.put(key, value);
    }

    public String getUri() {
        return uri;
    }

    public void setUri(String uri) {
        this.uri = uri;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public Map<String, String> getHeaders() {
        return headers;
    }

    public void setHeaders(Map<String, String> headers) {
        this.headers = headers;
    }

    public Map<String, String> getParameters() {
        return parameters;
    }

    public void setParameters(Map<String, String> parameters) {
        this.parameters = parameters;
    }

    public String getTraceId() {
        return traceId;
    }

    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    public String getSpanId() {
        return spanId;
    }

    public void setSpanId(String spanId) {
        this.spanId = spanId;
    }

    public Map<String, String> getCookies() {
        return cookies;
    }

    public void setCookies(Map<String, String> cookies) {
        this.cookies = cookies;
    }

    public long getDuration() {
        return duration;
    }

    public void setDuration(long duration) {
        this.duration = duration;
    }

    public long getStartMillis() {
        return startMillis;
    }

    public void setStartMillis(long startMillis) {
        this.startMillis = startMillis;
    }
}
