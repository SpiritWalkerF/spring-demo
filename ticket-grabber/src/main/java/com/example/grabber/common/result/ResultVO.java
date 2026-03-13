package com.example.grabber.common.result;

import com.example.grabber.enums.BizErrEnum;

/**
 * 统一响应结果封装
 *
 * @param <T> 返回数据类型
 * @author Developer
 * @date 2024-01-01
 */
public class ResultVO<T> {

    /**
     * 状态码
     */
    private Integer code;

    /**
     * 状态信息
     */
    private String message;

    /**
     * 返回数据
     */
    private T data;

    /**
     * 时间戳
     */
    private Long timestamp;

    public ResultVO() {
        this.timestamp = System.currentTimeMillis();
    }

    public ResultVO(Integer code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * 成功响应（带数据）
     */
    public static <T> ResultVO<T> ok(T data) {
        return new ResultVO<>(200, "success", data);
    }

    /**
     * 成功响应（带消息和数据）
     */
    public static <T> ResultVO<T> ok(String message, T data) {
        return new ResultVO<>(200, message, data);
    }

    /**
     * 成功响应（无数据）
     */
    public static <T> ResultVO<T> ok() {
        return new ResultVO<>(200, "success", null);
    }

    /**
     * 错误响应（带错误枚举）
     */
    public static <T> ResultVO<T> error(BizErrEnum errEnum) {
        return new ResultVO<>(errEnum.getCode(), errEnum.getMessage(), null);
    }

    /**
     * 错误响应（带代码和消息）
     */
    public static <T> ResultVO<T> error(Integer code, String message) {
        return new ResultVO<>(code, message, null);
    }

    /**
     * 错误响应（仅消息）
     */
    public static <T> ResultVO<T> error(String message) {
        return new ResultVO<>(500, message, null);
    }

    /**
     * 系统错误
     */
    public static <T> ResultVO<T> systemError() {
        return error(BizErrEnum.SYSTEM_ERROR);
    }

    // Getters and Setters
    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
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

    public Long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }
}
