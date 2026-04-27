package com.windingflow.lambda.util;

import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;

import javax.mail.Header;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

/**
 * @author xiaojunfeng
 * @description http tool
 * @date 2022/12/1
 */
@Slf4j
public class LambdaHttpUtil {

    public static void send(OutputStream outputStream, int statusCode, ByteArrayOutputStream body, Enumeration<Header> headers) throws IOException {
        ObjectMapper objectMapper = new ObjectMapper();
        // process headers
        Map<String, String> headerMap = new HashMap<String, String>();
        while (headers.hasMoreElements()) {
            Header header = headers.nextElement();
            headerMap.put(header.getName(), header.getValue());
        }
        APIGatewayProxyResponseEvent response = new APIGatewayProxyResponseEvent().withStatusCode(statusCode)
                .withHeaders(headerMap)
                .withBody(Base64.getEncoder().encodeToString(body.toByteArray()))
                .withIsBase64Encoded(Boolean.TRUE);
        outputStream.write(objectMapper.writeValueAsString(response)
                .getBytes(StandardCharsets.UTF_8));

    }

}
