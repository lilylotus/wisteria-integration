package cn.wisteria.common.util;

import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ApacheHttpClientUtilsTest {

    @Test
    void testGet() {
        String url = "http://127.0.0.1:54100/test/v5/ok";
        HttpGet get = new HttpGet(url);
        System.out.println(ApacheHttpClientUtils.executeResponseContent(get));
        ApacheHttpClientUtils.HttpResponse response = ApacheHttpClientUtils.get(url);
        System.out.println("success [" + response.isSuccess() + "]");
        System.out.println(response);
    }

    @Test
    void testPost() {
        String url = "http://127.0.0.1:54100/test/post/echo";
        Map<String, Object> body = new HashMap<>(8);
        body.put("data", "data");
        body.put("code", 2000);
        HttpPost post = ApacheHttpClientUtils.createJsonPost(url, body);
        System.out.println(ApacheHttpClientUtils.executeResponseContent(post));
    }

    @Test
    void testPostForm() {
        String url = "http://127.0.0.1:54100/test/cat/logout";
        Map<String, Object> body = new HashMap<>(8);
        body.put("data", "data");
        body.put("code", 2000);
        HttpPost post = ApacheHttpClientUtils.createFormUrlencodedPost(url, body);
        System.out.println(ApacheHttpClientUtils.executeResponseContent(post));
    }

    @Test
    void testHttpsGet() {
        String url = "https://server.self.sign.com/hello.html";
        System.out.println(ApacheHttpClientUtils.executeResponseContent(new HttpGet(url)));
    }

    @Test
    void testSafeHttpsGet() throws IOException {
        String url = "https://server.self.sign.com/hello.html";
//        String url = "https://www.baidu.com";
        try (CloseableHttpClient httpClient = ApacheHttpClientUtils.createSafeHttpClient()) {
            System.out.println(ApacheHttpClientUtils.executeResponseContent(httpClient, new HttpGet(url)));
        }
    }

    @Test
    void testSafeSelfSignHttpsGet() throws IOException {
        String url = "https://server.self.sign.com/hello.html";
//        String url = "https://www.baidu.com";
        String certPath = "C:\\Users\\Administrator\\Desktop\\ssl\\ca\\ca.crt";
        try (CloseableHttpClient httpClient = ApacheHttpClientUtils.createSafeSelfSignHttpClient(certPath)) {
            System.out.println(ApacheHttpClientUtils.executeResponseContent(httpClient, new HttpGet(url)));
        }
    }

}
