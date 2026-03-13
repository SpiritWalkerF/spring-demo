package com.example.grabber.enums;

/**
 * 业务异常枚举类
 *
 * @author Developer
 * @date 2024-01-01
 */
public enum BizErrEnum {

    /* --------------------------------------------- 任务相关错误 start --------------------------------------------- */
    /**
     * 任务 ID 不能为空，错误码：2001
     */
    TASK_ID_IS_NULL(2001, "TASK_ID_IS_NULL"),

    /**
     * 任务不存在，错误码：2002
     */
    TASK_NOT_FOUND(2002, "TASK_NOT_FOUND"),

    /**
     * 任务状态不允许操作，错误码：2003
     */
    TASK_STATUS_INVALID(2003, "TASK_STATUS_INVALID"),

    /**
     * 任务 URL 不能为空，错误码：2004
     */
    TASK_URL_IS_NULL(2004, "TASK_URL_IS_NULL"),

    /**
     * 任务参数配置错误，错误码：2005
     */
    TASK_CONFIG_ERROR(2005, "TASK_CONFIG_ERROR"),
    /* --------------------------------------------- 任务相关错误 end --------------------------------------------- */

    /* --------------------------------------------- 用户相关错误 start --------------------------------------------- */
    /**
     * 用户信息不能为空，错误码：2101
     */
    USER_INFO_IS_NULL(2101, "USER_INFO_IS_NULL"),

    /**
     * 支付账号不能为空，错误码：2102
     */
    PAYMENT_ACCOUNT_IS_NULL(2102, "PAYMENT_ACCOUNT_IS_NULL"),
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

    /**
     * 不支持的操作，错误码：9997
     */
    UNSUPPORTED_OPERATION(9997, "UNSUPPORTED_OPERATION"),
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
