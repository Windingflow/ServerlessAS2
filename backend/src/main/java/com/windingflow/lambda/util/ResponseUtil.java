package com.windingflow.lambda.util;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * @author xiaojunfeng
 * @description
 * @date 2022/12/10
 */
public class ResponseUtil {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    public static void result(OutputStream outputStream, Object obj) throws IOException {
        outputStream.write(OBJECT_MAPPER.writeValueAsString(obj)
                .getBytes(StandardCharsets.UTF_8));
    }

}
