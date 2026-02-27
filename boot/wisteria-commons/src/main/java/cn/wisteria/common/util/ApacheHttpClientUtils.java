package cn.wisteria.common.util;

import org.apache.hc.client5.http.ClientProtocolException;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.classic.methods.HttpUriRequest;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.entity.UrlEncodedFormEntity;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.apache.hc.client5.http.impl.io.DefaultHttpClientConnectionOperator;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.client5.http.io.HttpClientConnectionManager;
import org.apache.hc.client5.http.ssl.*;
import org.apache.hc.core5.http.*;
import org.apache.hc.core5.http.config.Registry;
import org.apache.hc.core5.http.config.RegistryBuilder;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.apache.hc.core5.http.message.BasicNameValuePair;
import org.apache.hc.core5.net.URIBuilder;
import org.apache.hc.core5.pool.PoolConcurrencyPolicy;
import org.apache.hc.core5.pool.PoolReusePolicy;
import org.apache.hc.core5.ssl.SSLContextBuilder;
import org.apache.hc.core5.ssl.SSLContexts;
import org.apache.hc.core5.util.TimeValue;
import org.apache.hc.core5.util.Timeout;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.net.ssl.SSLContext;
import java.io.Closeable;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.security.KeyManagementException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

/**
 * apache httpclient 工具类
 * HttpClient 5.x 版本实现
 */
public class ApacheHttpClientUtils {

    private static final Logger log = LoggerFactory.getLogger(ApacheHttpClientUtils.class);

    private ApacheHttpClientUtils() {
    }

    /**
     * Default value for max number od connections.
     */
    public static final int DEFAULT_MAX_CONNECTIONS = 200;

    /**
     * Default value for max number od connections per route.
     */
    public static final int DEFAULT_MAX_CONNECTIONS_PER_ROUTE = 50;

    /**
     * Default value for following redirects.
     */
    public static final boolean DEFAULT_FOLLOW_REDIRECTS = false;

    /**
     * Default value for connection timeout.
     */
    public static final long DEFAULT_REQUEST_CONNECTION_TIMEOUT = 5L;

    public static final long DEFAULT_RESPONSE_TIMEOUT = 5L;

    private static CloseableHttpClient httpClient;

    private static synchronized CloseableHttpClient defaultUnsafeHttpClient() {
        if (null == httpClient) {
            HttpClientConnectionManager connectionManager =
                unsafeConnectionManager(DEFAULT_MAX_CONNECTIONS, DEFAULT_MAX_CONNECTIONS_PER_ROUTE);
            httpClient = createHttpClient(connectionManager);
        }
        return httpClient;
    }

    public static CloseableHttpClient createHttpClient(final HttpClientConnectionManager connectionManager) {
        RequestConfig defaultRequestConfig = RequestConfig.custom()
            .setConnectionRequestTimeout(Timeout.ofSeconds(DEFAULT_REQUEST_CONNECTION_TIMEOUT)) // 从连接池获取连接超时
            .setResponseTimeout(Timeout.ofSeconds(DEFAULT_RESPONSE_TIMEOUT)) // 读取响应超时
            .setRedirectsEnabled(DEFAULT_FOLLOW_REDIRECTS)
            .build();

        final CloseableHttpClient httpClient = HttpClientBuilder.create()
            .disableCookieManagement()
            // 定期清理闲置连接
            .evictExpiredConnections()
            .evictIdleConnections(TimeValue.ofMinutes(10L))
            .useSystemProperties()
            .setConnectionManager(connectionManager)
            .setDefaultRequestConfig(defaultRequestConfig)
            .build();

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            if (null != httpClient) {
                try {
                    httpClient.close();
                } catch (IOException e) {
                    log.error("ApacheHttpClientUtils#httpClient close error", e);
                }
            }
            if (null != connectionManager) {
                try {
                    connectionManager.close();
                } catch (IOException e) {
                    log.error("ApacheHttpClientUtils#connectionManager close error", e);
                }
            }
        }, "ApacheHttpClientUtils#ShutdownHook"));

        return httpClient;
    }

    public static CloseableHttpClient createSafeHttpClient() {
        HttpClientConnectionManager connectionManager =
            safeConnectionManager(DEFAULT_MAX_CONNECTIONS, DEFAULT_MAX_CONNECTIONS_PER_ROUTE);
        return createHttpClient(connectionManager);
    }

    public static CloseableHttpClient createSafeSelfSignHttpClient(String certPath) {
        HttpClientConnectionManager connectionManager = selfSignConnectionManager(certPath);
        return createHttpClient(connectionManager);
    }

    public static HttpClientConnectionManager unsafeConnectionManager(int maxTotalConnections, int maxPerRoute) {
        SSLContext sslContext;
        try {
            // 创建信任所有证书的 SSLContext
            sslContext = SSLContexts.custom().loadTrustMaterial(new TrustAllStrategy()).build();
        } catch (NoSuchAlgorithmException | KeyManagementException | KeyStoreException e) {
            sslContext = SSLContexts.createDefault();
            log.warn("Error creating HttpClientConnectionManager", e);
        }

        DefaultClientTlsStrategy defaultClientTlsStrategy =
            new DefaultClientTlsStrategy(sslContext, HostnameVerificationPolicy.CLIENT, NoopHostnameVerifier.INSTANCE);

        Registry<TlsSocketStrategy> tlsSocketStrategyRegistry = RegistryBuilder.<TlsSocketStrategy>create()
            .register(URIScheme.HTTPS.id, defaultClientTlsStrategy)
            .build();

        // 创建自定义的ConnectionOperator
        DefaultHttpClientConnectionOperator operator = new DefaultHttpClientConnectionOperator(null, null, tlsSocketStrategyRegistry);

        PoolingHttpClientConnectionManager ccm =
            new PoolingHttpClientConnectionManager(operator, PoolConcurrencyPolicy.STRICT, PoolReusePolicy.FIFO,
                TimeValue.NEG_ONE_MILLISECOND, null);
        ccm.setMaxTotal(maxTotalConnections);
        ccm.setDefaultMaxPerRoute(maxPerRoute);

        return ccm;
    }

    public static HttpClientConnectionManager safeConnectionManager(int maxTotalConnections, int maxPerRoute) {
        PoolingHttpClientConnectionManager ccm = new PoolingHttpClientConnectionManager();
        ccm.setMaxTotal(maxTotalConnections);
        ccm.setDefaultMaxPerRoute(maxPerRoute);
        return ccm;
    }

    public static HttpClientConnectionManager selfSignConnectionManager(String certPath) {
        SSLContext sslContext;
        try {
            // 创建空的信任库
            KeyStore trustStore = KeyStore.getInstance(KeyStore.getDefaultType());
            trustStore.load(null, null);
            // 加载自签证书
            log.info("Load Self Sign Cert [{}]", certPath);
            try (FileInputStream fis = new FileInputStream(certPath)) {
                // 这里需要根据证书格式（PEM、DER等）进行解析
                // 简化示例，实际使用时需要适当的证书解析逻辑
                CertificateFactory cf = CertificateFactory.getInstance("X.509");
                Certificate cert = cf.generateCertificate(fis);
                // 使用证书的 subject 作为别名
                String alias = ((X509Certificate) cert).getSubjectX500Principal().getName();
                trustStore.setCertificateEntry(alias, cert);
            }
            // 创建 SSLContext
            sslContext = SSLContextBuilder.create().loadTrustMaterial(trustStore, null).build();
        } catch (Exception ex) {
            log.error("Create Self Sign Cert With Exception", ex);
            throw new IllegalArgumentException("Create Self Sign Cert With Exception");
        }

        DefaultClientTlsStrategy defaultClientTlsStrategy =
            new DefaultClientTlsStrategy(sslContext, HostnameVerificationPolicy.CLIENT, NoopHostnameVerifier.INSTANCE);

        Registry<TlsSocketStrategy> tlsSocketStrategyRegistry = RegistryBuilder.<TlsSocketStrategy>create()
            .register(URIScheme.HTTPS.id, defaultClientTlsStrategy)
            .build();

        // 创建自定义的ConnectionOperator
        DefaultHttpClientConnectionOperator operator = new DefaultHttpClientConnectionOperator(null, null, tlsSocketStrategyRegistry);

        PoolingHttpClientConnectionManager ccm =
            new PoolingHttpClientConnectionManager(operator, PoolConcurrencyPolicy.STRICT, PoolReusePolicy.LIFO,
                TimeValue.NEG_ONE_MILLISECOND, null);
        ccm.setMaxTotal(DEFAULT_MAX_CONNECTIONS);
        ccm.setDefaultMaxPerRoute(DEFAULT_MAX_CONNECTIONS_PER_ROUTE);
        return ccm;
    }

    /**
     * Creates a new Options Instance.
     *
     * @param connectTimeout  value.
     * @param readTimeout     value.
     * @param followRedirects if the request should follow 3xx redirections.
     */
    public static RequestConfig requestConfigOption(long connectTimeout, long readTimeout, boolean followRedirects) {
        return RequestConfig.custom()
            .setConnectionRequestTimeout(Timeout.ofSeconds(connectTimeout))
            .setResponseTimeout(Timeout.ofSeconds(readTimeout))
            .setRedirectsEnabled(followRedirects)
            .build();
    }

    public static void close(final Closeable closeable) {
        if (closeable != null) {
            try {
                closeable.close();
            } catch (Exception e) {
                // ignore
            }
        }
    }


    private static <R> R execute(CloseableHttpClient client, HttpUriRequest request,
                                 final Function<ClassicHttpResponse, R> func) {
        if (null == client || null == request) {
            return null;
        }
        try {
            return client.execute(request, resp -> {
                R result = func.apply(resp);
                EntityUtils.consume(resp.getEntity());
                close(resp);
                return result;
            });
        } catch (ClientProtocolException e) {
            String error = String.format("请求 [%s: %s] 协议异常", request.getMethod(), request.getPath());
            log.error(error, e);
        } catch (IOException e) {
            String error = String.format("请求 [%s: %s] IO异常", request.getMethod(), request.getPath());
            log.error(error, e);
        } catch (Exception ex) {
            String error = String.format("请求 [%s: %s] 其它异常", request.getMethod(), request.getPath());
            log.error(error, ex);
        }
        return null;
    }

    public static <R> R execute(HttpUriRequest request, Function<ClassicHttpResponse, R> func) {
        return execute(defaultUnsafeHttpClient(), request, func);
    }

    private static HttpResponse executeInternal(CloseableHttpClient client, HttpUriRequest request) {
        return execute(client, request, response -> {
            int statusCode = response.getCode();
            Header[] headers = response.getHeaders();
            try {
                String body = null;
                if (null != response.getEntity()) {
                    body = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
                }
                return new HttpResponse(statusCode, headers, body, null);
            } catch (Exception ex) {
                String error = String.format("获取响应内容 [%s: %s] 异常", request.getMethod(), request.getPath());
                log.error(error, ex);
                return new HttpResponse(statusCode, headers, null, ex.getMessage());
            }
        });
    }

    public static String executeResponseContent(CloseableHttpClient client, HttpUriRequest request) {
        HttpResponse result = executeInternal(client, request);
        if (null == result) {
            return null;
        } else {
            return result.getBody();
        }
    }

    public static String executeResponseContent(HttpUriRequest request) {
        return executeResponseContent(defaultUnsafeHttpClient(), request);
    }

    public static HttpResponse executeHttpResponse(HttpUriRequest request) {
        return executeInternal(defaultUnsafeHttpClient(), request);
    }

    public static HttpResponse get(String url, Map<String, String> headers, Map<String, String> params) {
        HttpGet get;
        try {
            URIBuilder uriBuilder = new URIBuilder(url);
            if (null != headers) {
                params.forEach(uriBuilder::setParameter);
            }
            get = new HttpGet(uriBuilder.build());
            if (null != headers) {
                headers.forEach(get::setHeader);
            }
        } catch (URISyntaxException e) {
            log.error("构建 GET 请求 [{}] 异常", url, e);
            return new HttpResponse(HttpStatus.SC_SERVER_ERROR, null, null, "构建 GET 请求异常 [" + e.getMessage() + "]");
        }
        return executeHttpResponse(get);
    }

    public static HttpResponse get(String url) {
        return get(url, null, null);
    }

    public static HttpResponse get(String url, Map<String, String> params) {
        return get(url, null, params);
    }

    public static void requestSetHeaders(HttpUriRequest request, Map<String, String> headers) {
        if (null == request || null == headers) {
            return;
        }
        headers.forEach(request::setHeader);
    }

    public static HttpPost createJsonPost(String url, Map<String, Object> body) {
        return createJsonPost(url, JacksonUtils.toJson(body));
    }

    public static HttpPost createJsonPost(String url, String body) {
        HttpPost post = new HttpPost(url);
        StringEntity bodyEntity = new StringEntity(body, StandardCharsets.UTF_8);
        post.setEntity(bodyEntity);
        post.setHeader("Content-Type", ContentType.APPLICATION_JSON.getMimeType());
        return post;
    }

    public static HttpPost createFormUrlencodedPost(String url, Map<String, Object> form) {
        HttpPost post = new HttpPost(url);
        // 创建 NameValuePair 列表
        List<NameValuePair> paramsList = new ArrayList<>();
        for (Map.Entry<String, Object> entry : form.entrySet()) {
            paramsList.add(new BasicNameValuePair(entry.getKey(), Objects.toString(entry.getValue(), "")));
        }
        UrlEncodedFormEntity urlEncodedFormEntity = new UrlEncodedFormEntity(paramsList);
        post.setEntity(urlEncodedFormEntity);
        post.setHeader("Content-Type", ContentType.APPLICATION_FORM_URLENCODED.getMimeType());
        return post;
    }

    public static <R> R executeJsonPost(String url, String body, Class<R> ret) {
        HttpPost post = new HttpPost(url);
        StringEntity bodyEntity = new StringEntity(body, StandardCharsets.UTF_8);
        post.setEntity(bodyEntity);
        Function<ClassicHttpResponse, R> func = resp -> {
            InputStream inputStream = entityContent(resp);
            if (null != inputStream) {
                return JacksonUtils.toObj(inputStream, ret);
            }
            return null;
        };
        return execute(post, func);
    }

    public static InputStream entityContent(ClassicHttpResponse response) {
        HttpEntity entity = response.getEntity();
        if (entity == null) {
            return null;
        }
        if (entity.isStreaming()) {
            try {
                return entity.getContent();
            } catch (IOException e) {
                throw new IllegalCallerException("获取请求数据流异常", e);
            }
        }
        return null;
    }

    /* ==================== 响应封装类 ==================== */

    public static class HttpResponse {
        private final int statusCode;
        private final Header[] headers;
        private final String body;
        private final String error;

        public HttpResponse(int statusCode, Header[] headers, String body, String error) {
            this.statusCode = statusCode;
            this.headers = (null == headers ? new Header[0] : headers);
            this.body = body;
            this.error = error;
        }

        public int getStatusCode() {
            return statusCode;
        }

        public String getBody() {
            return body;
        }

        public Header[] getHeaders() {
            return headers;
        }

        public String getHeader(String name) {
            if (name == null) {
                return null;
            }
            for (Header header : headers) {
                if (name.equalsIgnoreCase(header.getName())) {
                    return header.getValue();
                }
            }
            return null;
        }

        public boolean isSuccess() {
            return statusCode >= 200 && statusCode < 300;
        }

        public String getError() {
            return error;
        }

        @Override
        public String toString() {
            return "HttpResponse{" +
                "statusCode=" + statusCode +
                ", body='" + (body != null ? body.substring(0, Math.min(body.length(), 100)) : "") + "...'" +
                ", error='" + (error != null ? error.substring(0, Math.min(error.length(), 100)) : "") + "...'" +
                '}';
        }
    }

}
