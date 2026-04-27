package com.windingflow.lambda.common.model;

import org.slf4j.event.Level;

/**
 * @author xiaojunfeng
 * @description
 * @date 2022/11/26
 */
public class StatusCode {

    public static final StatusCode SUCCESS;
    public static final StatusCode UNKNOWN_EXCEPTION;
    public static final StatusCode BUSINESS_EXCEPTION;
    public static final StatusCode REQUEST_PARAM_ILLEGAL;
    public static final StatusCode SERVICE_NOT_AVAILABLE;
    public static final StatusCode AS2_PARTNERSHIP_NOT_EXISTS;
    public static final StatusCode REQUEST_HEADER_MISSING;
    public static final StatusCode AS2_CERT_NOT_EXISTS;
    public static final StatusCode AS2_CERT_LOAD_FAILED;
    public static final StatusCode AS2_CERT_ALIAS_ALREADY_EXISTS;
    public static final StatusCode NO_SUCH_FIELD;
    public static final StatusCode OBJECT_ALREADY_EXISTS;
    public static final StatusCode AS2_ALREADY_EXISTS;
    public static final StatusCode NO_PERMISSION;
    public static final StatusCode AS2_PARTNER_ALREADY_EXISTS;
    public static final StatusCode TOKEN_ALREADY_EXPIRED;
    public static final StatusCode TOKEN_IS_REQUIRED;
    public static final StatusCode TOKEN_NO_MATCHING_VERIFIERS;
    public static final StatusCode TOKEN_IS_FORBIDDEN;


    static {
        SUCCESS = new StatusCode("0000", "success", Level.INFO);
        UNKNOWN_EXCEPTION = new StatusCode("9999", "unknown exception", Level.ERROR);
        REQUEST_PARAM_ILLEGAL = new StatusCode("1001", "request param illegal", Level.WARN);
        SERVICE_NOT_AVAILABLE = new StatusCode("1002", "service not available", Level.WARN);
        AS2_PARTNERSHIP_NOT_EXISTS = new StatusCode("1003", "as2 partnership not exists, from [%s] to [%s]", Level.ERROR);
        BUSINESS_EXCEPTION = new StatusCode("1004", "business exception", Level.ERROR);
        REQUEST_HEADER_MISSING = new StatusCode("1005", "request header missing : [%s]", Level.ERROR);
        AS2_CERT_NOT_EXISTS = new StatusCode("1006", "as2 cert not exists : [%s]", Level.ERROR);
        AS2_CERT_LOAD_FAILED = new StatusCode("1007", "as2 cert load error : [%s]", Level.ERROR);
        AS2_CERT_ALIAS_ALREADY_EXISTS = new StatusCode("1008", "as2 cert alias already exists : [%s]", Level.ERROR);
        AS2_ALREADY_EXISTS = new StatusCode("1009", "Error: AS2 ID already exists", Level.ERROR);
        AS2_PARTNER_ALREADY_EXISTS = new StatusCode("1010", "Error: Partner already exists", Level.ERROR);
        NO_SUCH_FIELD = new StatusCode("9001", "Error: NoSuchField in %s for %s.  Cause:", Level.ERROR);
        OBJECT_ALREADY_EXISTS = new StatusCode("9002", "Error: Object already exists", Level.ERROR);
        NO_PERMISSION = new StatusCode("9003", "No permission to operate", Level.ERROR);
        TOKEN_ALREADY_EXPIRED = new StatusCode("9004", "token is already expired, expired time is %s", Level.ERROR);
        TOKEN_IS_REQUIRED = new StatusCode("9005", "token is required", Level.ERROR);
        TOKEN_NO_MATCHING_VERIFIERS = new StatusCode("9006", "JWS object rejected: No matching verifier(s) found", Level.ERROR);
        TOKEN_IS_FORBIDDEN = new StatusCode("9007", "token is forbidden to request", Level.ERROR);
    }

    private final String code;

    private final String msg;

    private final Level level;

    private final Object[] args;

    public StatusCode(String code, String msg, Level level) {
        this.code = code;
        this.msg = msg;
        this.level = level;
        args = null;
    }


    public StatusCode(String code, String msg, Level level, Object... args) {
        this.code = code;
        this.msg = msg;
        this.level = level;
        this.args = args;
    }

    public StatusCode code(String code) {
        return new StatusCode(code, this.msg, this.level);
    }

    public StatusCode message(String message) {
        return new StatusCode(this.code, message, this.level);
    }

    public StatusCode args(Object... args) {
        return new StatusCode(this.code, this.msg, this.level, args);
    }

    public String getCode() {
        return this.code;
    }

    public String getMsg() {
        return this.msg;
    }

    public Level getLevel() {
        return this.level;
    }

    public Object[] getArgs() {
        return args;
    }

    public boolean containsArgs() {
        return (this.args != null) && (this.args.length > 0);
    }

}
