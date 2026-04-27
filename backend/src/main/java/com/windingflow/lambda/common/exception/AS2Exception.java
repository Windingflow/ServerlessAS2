package com.windingflow.lambda.common.exception;

import com.windingflow.lambda.common.model.StatusCode;

/**
 * @author xiaojunfeng
 * @description
 * @date 2022/11/27
 */
public class AS2Exception extends RuntimeException {

    private transient StatusCode code;

    public AS2Exception() {
        this.code = StatusCode.UNKNOWN_EXCEPTION;
    }

    public AS2Exception(String message) {
        super(message);
        this.code = StatusCode.UNKNOWN_EXCEPTION;
        this.code = this.code.message(message);
    }

    public AS2Exception(StatusCode code) {
        super(code.getMsg());
        this.code = StatusCode.UNKNOWN_EXCEPTION;
        this.code = code;
    }

    public AS2Exception(String message, StatusCode code) {
        super(message);
        this.code = StatusCode.UNKNOWN_EXCEPTION;
        this.code = code.message(message);
    }

    public AS2Exception(String message, Throwable cause) {
        super(message, cause);
        this.code = StatusCode.UNKNOWN_EXCEPTION;
        this.code.message(message);
    }

    public AS2Exception(String message, Throwable cause, StatusCode code) {
        super(message, cause);
        this.code = StatusCode.UNKNOWN_EXCEPTION;
        this.code = code.message(message);
    }

    public AS2Exception(Throwable cause, StatusCode code) {
        super(cause);
        this.code = StatusCode.UNKNOWN_EXCEPTION;
        this.code = code;
    }

    public StatusCode getCode() {
        return this.code;
    }




}
