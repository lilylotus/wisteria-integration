package cn.wisteria.boot.util;

import cn.wisteria.boot.filter.RepeatableReadRequestWrapper;
import cn.wisteria.common.util.JacksonUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.util.StringUtils;
import org.springframework.web.util.ContentCachingRequestWrapper;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Map;

public class RequestBodyReaderUtils {

    private RequestBodyReaderUtils() {
    }

    /**
     * 从请求中读取字符串
     */
    public String readAsString(HttpServletRequest request) {
        if (request instanceof RepeatableReadRequestWrapper) {
            return ((RepeatableReadRequestWrapper) request).getBodyContent();
        } else if (request instanceof ContentCachingRequestWrapper) {
            ContentCachingRequestWrapper wrapper = (ContentCachingRequestWrapper) request;
            byte[] content = wrapper.getContentAsByteArray();
            if (content.length > 0) {
                return new String(content, StandardCharsets.UTF_8);
            }
        }
        return null;
    }

    /**
     * 从请求中读取字节数组
     */
    public byte[] readAsBytes(HttpServletRequest request) {
        if (request instanceof RepeatableReadRequestWrapper) {
            return ((RepeatableReadRequestWrapper) request).getBody();
        } else if (request instanceof ContentCachingRequestWrapper) {
            ContentCachingRequestWrapper wrapper = (ContentCachingRequestWrapper) request;
            return wrapper.getContentAsByteArray();
        }
        return null;
    }

    /**
     * 从请求中读取为指定类型（JSON）
     */
    public <T> T readAsObject(HttpServletRequest request, Class<T> clazz) {
        String body = readAsString(request);
        if (StringUtils.hasText(body)) {
            return JacksonUtils.toObj(body, clazz);
        }
        return null;
    }

    /**
     * 从请求中读取为 Map（JSON）
     */
    public Map<String, Object> readAsMap(HttpServletRequest request) {
        String body = readAsString(request);
        if (body != null && !body.isEmpty()) {
            return JacksonUtils.toObj(body, JacksonUtils.MAP_OBJECT_REFERENCE);
        }
        return Collections.emptyMap();
    }

    /**
     * 检查请求体是否为空
     */
    public boolean isBodyEmpty(HttpServletRequest request) {
        if (request instanceof RepeatableReadRequestWrapper) {
            return ((RepeatableReadRequestWrapper) request).isBodyEmpty();
        } else if (request instanceof ContentCachingRequestWrapper) {
            ContentCachingRequestWrapper wrapper = (ContentCachingRequestWrapper) request;
            return wrapper.getContentAsByteArray().length == 0;
        }
        return true;
    }

}
