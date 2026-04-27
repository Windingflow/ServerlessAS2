package com.windingflow.lambda.common.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import software.amazon.awssdk.utils.StringUtils;

import java.util.Objects;

/**
 * @author xiaojunfeng
 * @description 基础返回体
 * @date 2022/11/26
 */
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class BaseResponse<T> {
    private String code;

    private String msg;

    private T data;

    public boolean isSuccess() {
        return Objects.equals(StatusCode.SUCCESS.getCode(), this.code);
    }

    public static <U> BaseResponse<U> success() {
        return buildResponse(StatusCode.SUCCESS);
    }

    public static <U> BaseResponse<U> success(U data) {
        return buildResponse(StatusCode.SUCCESS, data);
    }

    public static <U> BaseResponse<U> success(String message) {
        return buildResponse(StatusCode.SUCCESS.message(message));
    }

    public static <U> BaseResponse<U> success(U data, String message) {
        return buildResponse(StatusCode.SUCCESS.message(message), data);
    }

    public static <U> BaseResponse<U> error() {
        return buildResponse(StatusCode.UNKNOWN_EXCEPTION);
    }

    public static <U> BaseResponse<U> error(U data) {
        return buildResponse(StatusCode.UNKNOWN_EXCEPTION, data);
    }

    public static <U> BaseResponse<U> error(String message) {
        return buildResponse(StatusCode.UNKNOWN_EXCEPTION.message(message));
    }

    public static <U> BaseResponse<U> judge(Boolean isSuccess) {
        return judge(isSuccess, (String) null);
    }

    public static <U> BaseResponse<U> judge(Boolean isSuccess, String message) {
        if (isSuccess) {
            return buildResponse(StatusCode.SUCCESS);
        }
        if (StringUtils.isEmpty(message)) {
            return buildResponse(StatusCode.BUSINESS_EXCEPTION);
        }
        return buildResponse(StatusCode.BUSINESS_EXCEPTION.message(message));

    }

    public static <U> BaseResponse<U> judge(Boolean isSuccess, StatusCode statusCode) {
        if (isSuccess) {
            return buildResponse(StatusCode.SUCCESS);
        }
        return buildResponse(statusCode);
    }

    public static <U> BaseResponse<U> error(StatusCode statusCode) {
        return buildResponse(statusCode);
    }

    public static <U> BaseResponse<U> error(StatusCode statusCode, String otherMsg) {
        return buildResponse(statusCode.message(statusCode.getMsg() + " " + otherMsg));
    }

    public static <U> BaseResponse<U> buildResponse(StatusCode statusCode) {
        BaseResponse<U> response = new BaseResponse<U>();
        response.setCode(statusCode.getCode());
        response.setMsg(statusCode.containsArgs() ? String.format(statusCode.getMsg(), statusCode.getArgs())
                : statusCode.getMsg());
        return response;
    }

    public static <U> BaseResponse<U> buildResponse(StatusCode statusCode, U data) {
        BaseResponse<U> response = new BaseResponse<U>();
        response.setCode(statusCode.getCode());
        response.setMsg(statusCode.containsArgs() ? String.format(statusCode.getMsg(), statusCode.getArgs())
                : statusCode.getMsg());
        response.setData(data);
        return response;
    }

}
