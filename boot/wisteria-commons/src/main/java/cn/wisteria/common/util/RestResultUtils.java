package cn.wisteria.common.util;

import cn.wisteria.common.constant.WisteriaErrorCode;
import cn.wisteria.common.model.RestResult;

import java.util.Map;

public class RestResultUtils {

    private RestResultUtils() {
    }

    public static final int DEFAULT_SUCCESS_CODE = 200;

    public static final int DEFAULT_SERVER_ERROR_CODE = 400;

    public static final int DEFAULT_INTERNAL_ERROR_CODE = 500;

    public static <T> RestResult<T> success() {
        return RestResultUtils.<T>builder().withCode(DEFAULT_SUCCESS_CODE).build();
    }

    public static <T> RestResult<T> success(T data) {
        return RestResultUtils.<T>builder().withCode(DEFAULT_SUCCESS_CODE).withData(data).build();
    }

    public static <T> RestResult<T> success(String msg, T data) {
        return RestResultUtils.<T>builder().withCode(DEFAULT_SUCCESS_CODE).withMsg(msg).withData(data).build();
    }

    public static <T> RestResult<T> success(int code, T data) {
        return RestResultUtils.<T>builder().withCode(code).withData(data).build();
    }

    public static <T> RestResult<T> failed() {
        return RestResultUtils.<T>builder().withCode(DEFAULT_SERVER_ERROR_CODE).build();
    }

    public static <T> RestResult<T> failed(WisteriaErrorCode error) {
        return RestResultUtils.<T>builder().withCode(error.getCode()).withMsg(error.getMessage()).build();
    }

    public static <T> RestResult<T> failed(String errMsg) {
        return RestResultUtils.<T>builder().withCode(DEFAULT_SERVER_ERROR_CODE).withMsg(errMsg).build();
    }

    public static <T> RestResult<T> failed(String errMsg, Map<String, String> errors) {
        return RestResultUtils.<T>builder().withCode(DEFAULT_SERVER_ERROR_CODE).withMsg(errMsg).withErrors(errors).build();
    }

    public static <T> RestResult<T> failed(int code, String errMsg) {
        return RestResultUtils.<T>builder().withCode(code).withMsg(errMsg).build();
    }

    public static <T> RestResult<T> failedInternal(String errMsg) {
        return RestResultUtils.<T>builder().withCode(DEFAULT_INTERNAL_ERROR_CODE).withMsg(errMsg).build();
    }

    public static <T> RestResult<T> failed(int code, T data) {
        return RestResultUtils.<T>builder().withCode(code).withData(data).build();
    }

    public static <T> RestResult<T> failed(int code, T data, String errMsg) {
        return RestResultUtils.<T>builder().withCode(code).withData(data).withMsg(errMsg).build();
    }

    public static <T> RestResult<T> failedWithMsg(int code, String errMsg) {
        return RestResultUtils.<T>builder().withCode(code).withMsg(errMsg).build();
    }

    public static <T> ResResultBuilder<T> builder() {
        return new ResResultBuilder<>();
    }

    public static final class ResResultBuilder<T> {

        private int code;

        private String errMsg;

        private Map<String, String> errors;

        private T data;

        private ResResultBuilder() {
        }

        public ResResultBuilder<T> withCode(int code) {
            this.code = code;
            return this;
        }

        public ResResultBuilder<T> withMsg(String errMsg) {
            this.errMsg = errMsg;
            return this;
        }

        public ResResultBuilder<T> withErrors(Map<String, String> errors) {
            this.errors = errors;
            return this;
        }

        public ResResultBuilder<T> withData(T data) {
            this.data = data;
            return this;
        }

        /**
         * Build result.
         *
         * @return result
         */
        public RestResult<T> build() {
            RestResult<T> restResult = new RestResult<>();
            restResult.setCode(code);
            restResult.setMessage(errMsg);
            restResult.setData(data);
            restResult.setErrors(errors);
            return restResult;
        }
    }

}
