package com.windingflow.lambda.pojo.dto;

import com.windingflow.lambda.common.model.StatusCode;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author xiaojunfeng
 * @description
 * @date 2023/4/12
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BaseResponse {

    private String code;

    private String msg;

    private Object data;

    public static BaseResponse defaultRes() {
        return new BaseResponse("0000", "success", null);
    }

    public BaseResponse error(String code, String msg) {
        this.code = code;
        this.msg = msg;
        this.data = null;
        return this;
    }

    public BaseResponse error(StatusCode statusCode) {
        this.code = statusCode.getCode();
        this.msg = String.format(statusCode.getMsg(), statusCode.getArgs());
        this.data = null;
        return this;
    }

    public BaseResponse success(Object data) {
        this.code = "0000";
        this.data = data;
        return this;
    }

}
