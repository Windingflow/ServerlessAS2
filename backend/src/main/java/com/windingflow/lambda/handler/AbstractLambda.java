package com.windingflow.lambda.handler;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.windingflow.lambda.pojo.serializer.AttributeValueJsonSerializer;
import lombok.Data;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.util.LinkedHashMap;
import java.util.List;

/**
 * @author xiaojunfeng
 * @description
 * @date 2023/4/12
 */
@Slf4j
public abstract class AbstractLambda implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent>, BaseLambda {

    public String getValueIgnoreCase(LinkedHashMap<String, String> headers, String key) {
        String value = headers.get(key);
        return StringUtils.isNotEmpty(value) ? value : (headers.containsKey(key.toLowerCase()) ? headers.get(key.toLowerCase()) : headers.get(key.toUpperCase()));
    }

    @Getter
    protected String prefix;

    protected static final ThreadLocal<RequestAuthentication> REQUEST_AUTHENTICATION_THREAD_LOCAL = new ThreadLocal<RequestAuthentication>();
    private List<Object> dsList;

    public AbstractLambda() {
        SimpleModule module = new SimpleModule();
        module.addSerializer(AttributeValue.class, new AttributeValueJsonSerializer());
        objectMapper.registerModule(module);
    }

    void validateAndVerify(APIGatewayProxyRequestEvent request, Context context) throws Exception {
        String appId = request.getHeaders().get("appId");
        appId = StringUtils.isNoneBlank(appId) ? appId : "appId";
        RequestAuthentication requestAuthentication = new RequestAuthentication();
        String tenantId = request.getHeaders().get("appId");
        tenantId = StringUtils.isNoneBlank(tenantId) ? tenantId : "tenantId";
        requestAuthentication.setTenantId(tenantId);
        requestAuthentication.setAppId(appId);
        requestAuthentication.setUid("admin");
        log.info("Request authentitcation is {}", requestAuthentication);
        REQUEST_AUTHENTICATION_THREAD_LOCAL.set(requestAuthentication);
    }


    @Data
    public static class RequestAuthentication {

        private String tenantId;

        private String appId;

        private String uid;

    }
}
