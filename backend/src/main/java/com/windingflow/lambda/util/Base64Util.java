package com.windingflow.lambda.util;

import java.util.Base64;

public class Base64Util {

    public static String parseBody(String base64) {
        // 判断是否是base64字符串
        if (base64.matches("^([A-Za-z0-9+/]{4})*([A-Za-z0-9+/]{4}|[A-Za-z0-9+/]{3}=|[A-Za-z0-9+/]{2}==)$")) {
            return new String(Base64.getDecoder().decode(base64));
        } else {
            return base64;
        }
    }

}
