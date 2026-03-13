package com.example.demo.common.enums;

/**
 * 业务异常枚举类
 * 定义业务相关的错误码和错误信息
 */
public enum BizErrEnum {

    /* --------------------------------------------- 用户相关错误 start --------------------------------------------- */
    /**
     * 用户 ID 不能为空，错误码：1001
     */
    USER_ID_IS_NULL(1001, "USER_ID_IS_NULL"),

    /**
     * 用户名不能为空，错误码：1002
     */
    USER_NAME_IS_NULL(1002, "USER_NAME_IS_NULL"),

    /**
     * 用户名已存在，错误码：1003
     */
    USER_NAME_ALREADY_EXISTS(1003, "USER_NAME_ALREADY_EXISTS"),

    /**
     * 用户不存在，错误码：1004
     */
    USER_NOT_FOUND(1004, "USER_NOT_FOUND"),

    /**
     * 邮箱格式不正确，错误码：1005
     */
    USER_EMAIL_INVALID(1005, "USER_EMAIL_INVALID"),

    /**
     * 用户年龄不能为空，错误码：1006
     */
    USER_AGE_IS_NULL(1006, "USER_AGE_IS_NULL"),

    /**
     * 用户年龄超出范围，错误码：1007
     */
    USER_AGE_OUT_OF_RANGE(1007, "USER_AGE_OUT_OF_RANGE"),
    /* --------------------------------------------- 用户相关错误 end --------------------------------------------- */

    /* --------------------------------------------- 公共错误 start --------------------------------------------- */
    /**
     * 系统错误，错误码：9999
     */
    SYSTEM_ERROR(9999, "SYSTEM_ERROR"),

    /**
     * 参数校验失败，错误码：9998
     */
    PARAM_VALIDATION_ERROR(9998, "PARAM_VALIDATION_ERROR"),
    /* --------------------------------------------- 公共错误 end --------------------------------------------- */;

    private final int code;
    private final String message;

    BizErrEnum(int code, String message) {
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
