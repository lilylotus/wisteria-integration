package cn.wisteria.common.model;

import java.io.Serializable;
import java.util.Map;

public class RestResult<T> implements Serializable {

    private static final long serialVersionUID = 6095411111316185222L;

    private int code;

    private String message;

    private Map<String, String> errors;

    private T data;

    public RestResult() {
    }

    public RestResult(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public RestResult(int code, T data) {
        this.code = code;
        this.data = data;
    }

    public RestResult(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public Map<String, String> getErrors() {
        return errors;
    }

    public void setErrors(Map<String, String> errors) {
        this.errors = errors;
    }

    @Override
    public String toString() {
        return "RestResult{" +
            "code=" + code +
            ", message='" + message + '\'' +
            ", errors='" + errors + '\'' +
            ", data=" + data +
            '}';
    }

}
