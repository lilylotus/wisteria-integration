package cn.wisteria.boot.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

public class RepeatableReadOnceRequestFilter extends OncePerRequestFilter {


    private static final Logger log = LoggerFactory.getLogger(RepeatableReadOnceRequestFilter.class);

    // 需要处理的 Content-Type
    private static final String[] SUPPORTED_CONTENT_TYPES = {
        "application/json",
        "application/xml",
        "text/plain",
        "application/x-www-form-urlencoded",
        "multipart/form-data"
    };

    // 需要处理的 HTTP 方法
    private static final Set<String> SUPPORTED_METHODS = new HashSet<>(16);
    private static final Set<String> NOT_SUPPORTED_METHODS = new HashSet<>(16);

    // 排除的 URL 模式
    private static final String[] EXCLUDE_URL_PATTERNS = {
        "/actuator/**",
        "/swagger-ui/**",
        "/v3/api-docs/**",
        "/webjars/**",
        "/favicon.ico"
    };

    static {
        SUPPORTED_METHODS.add("POST");
        SUPPORTED_METHODS.add("PUT");
        SUPPORTED_METHODS.add("PATCH");
        SUPPORTED_METHODS.add("DELETE");
        NOT_SUPPORTED_METHODS.add("GET");
        NOT_SUPPORTED_METHODS.add("HEAD");
        NOT_SUPPORTED_METHODS.add("OPTIONS");
    }

    // 最大请求体大小（默认 50MB）
    private static final long MAX_BODY_SIZE = 50 * 1024 * 1024L;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String requestURI = request.getRequestURI();

        // 检查 HTTP 方法
        String method = request.getMethod();
        if (NOT_SUPPORTED_METHODS.contains(method)) {
            return true;
        }

        // 检查是否在排除列表中
        for (String pattern : EXCLUDE_URL_PATTERNS) {
            if (requestURI.startsWith(pattern.replace("**", ""))) {
                return true;
            }
        }

        // 检查 Content-Type
        String contentType = request.getContentType();
        if (contentType == null) {
            return true;
        }

        boolean contentTypeSupported = false;
        for (String supportedType : SUPPORTED_CONTENT_TYPES) {
            if (contentType.startsWith(supportedType)) {
                contentTypeSupported = true;
                break;
            }
        }

        return !contentTypeSupported;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
        throws ServletException, IOException {
        log.info("RepeatableReadRequestFilter Start");

        // 检查请求体大小
        long contentLength = request.getContentLengthLong();
        if (contentLength > MAX_BODY_SIZE) {
            response.sendError(HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE, "Request body too large");
            return;
        }

        HttpServletRequest wrappedRequest;

        // 根据请求类型选择合适的包装器
        String contentType = request.getContentType();
        if (contentType != null && contentType.startsWith("multipart/form-data")) {
            // 对于文件上传请求，使用 Spring 的包装器
            wrappedRequest = new ContentCachingRequestWrapper(request);
        } else {
            // 对于其他请求，使用自定义包装器
            wrappedRequest = new RepeatableReadRequestWrapper(request, response);
        }

        // 记录请求信息（可选）
        logRequestInfo(wrappedRequest);

        try {
            // 继续过滤器链
            filterChain.doFilter(wrappedRequest, response);
        } finally {
            // 清理资源（如果需要）
            cleanup(wrappedRequest);
            log.info("RepeatableReadRequestFilter End");
        }
    }

    private void logRequestInfo(HttpServletRequest request) {
        if (log.isDebugEnabled()) {
            log.debug("Request URL: {}", request.getRequestURL());
            log.debug("Request Method: {}", request.getMethod());
            log.debug("Content-Type: {}", request.getContentType());

            if (request instanceof RepeatableReadRequestWrapper) {
                RepeatableReadRequestWrapper wrapper = (RepeatableReadRequestWrapper) request;
                log.debug("Body Length: {} bytes", wrapper.getBodyLength());

                // 仅记录小请求体
                if (wrapper.getBodyLength() < 1024) {
                    log.debug("Body Content: {}", wrapper.getBodyContent());
                }
            }
        }
    }

    private void cleanup(HttpServletRequest request) {
        // 如果需要清理资源，可以在这里进行
    }

}
