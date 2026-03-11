package cn.wisteria.boot.filter;

import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class RepeatableReadRequestWrapper extends HttpServletRequestWrapper {

    /**
     * 缓存请求体字节数据
     */
    private final byte[] body;

    private final String bodyContent;

    public RepeatableReadRequestWrapper(HttpServletRequest request, HttpServletResponse response) throws IOException {
        super(request);
        request.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        this.body = parseRequestBody(request);
        this.bodyContent = new String(body, getCharacterEncoding(request));
    }

    public RepeatableReadRequestWrapper(ServletRequest request, ServletResponse response) throws IOException {
        super((HttpServletRequest) request);
        request.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        this.body = parseRequestBody(request);
        this.bodyContent = new String(body, getCharacterEncoding(request));
    }

    private String getCharacterEncoding(ServletRequest request) {
        String encoding = request.getCharacterEncoding();
        return encoding == null ? StandardCharsets.UTF_8.name() : encoding;
    }

    private byte[] parseRequestBody(ServletRequest request) throws IOException {
        try (ServletInputStream in = request.getInputStream()) {
            return in.readAllBytes();
        }
    }

    @Override
    public BufferedReader getReader() throws IOException {
        return new BufferedReader(new InputStreamReader(getInputStream(), StandardCharsets.UTF_8));
    }

    @Override
    public ServletInputStream getInputStream() throws IOException {
        final ByteArrayInputStream bais = new ByteArrayInputStream(body);
        return new ServletInputStream() {

            @Override
            public int read() throws IOException {
                return bais.read();
            }

            @Override
            public boolean isFinished() {
                return bais.available() == 0;
            }

            @Override
            public boolean isReady() {
                return true;
            }

            @Override
            public void setReadListener(ReadListener readListener) {
                throw new UnsupportedOperationException("Not implemented");
            }
        };
    }

    public byte[] getBody() {
        return body;
    }

    public String getBodyContent() {
        return bodyContent;
    }

    /**
     * 获取请求体长度
     */
    public int getBodyLength() {
        return body.length;
    }

    /**
     * 判断请求体是否为空
     */
    public boolean isBodyEmpty() {
        return body.length == 0;
    }

}
