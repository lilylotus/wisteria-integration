package cn.wisteria.common.constant;

public enum WisteriaErrorCode {

    SERVER_INNER_ERROR(500, "服务内部异常");

    private final int code;

    private final String message;

    WisteriaErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
