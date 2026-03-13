package com.example.grabber.common.exception;

import com.example.grabber.enums.BizErrEnum;

/**
 * 业务异常类
 *
 * @author Developer
 * @date 2024-01-01
 */
public class BizException extends RuntimeException {

    private final Integer code;

    public BizException(BizErrEnum errEnum) {
        super(errEnum.getMessage());
        this.code = errEnum.getCode();
    }

    public BizException(BizErrEnum errEnum, String message) {
        super(message);
        this.code = errEnum.getCode();
    }

    public BizException(Integer code, String message) {
        super(message);
        this.code = code;
    }

    public BizException(String message) {
        super(message);
        this.code = 500;
    }

    public Integer getCode() {
        return code;
    }
}
