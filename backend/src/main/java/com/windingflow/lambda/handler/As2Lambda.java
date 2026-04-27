package com.windingflow.lambda.handler;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.date.DateUtil;
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.windingflow.lambda.common.exception.AS2Exception;
import com.windingflow.lambda.common.model.Assert;
import com.windingflow.lambda.common.model.DynamodbWrapper;
import com.windingflow.lambda.common.model.StatusCode;
import com.windingflow.lambda.pojo.As2;
import com.windingflow.lambda.pojo.dto.As2QueryReq;
import com.windingflow.lambda.pojo.dto.BaseResponse;
import com.windingflow.lambda.pojo.dto.Page;
import com.windingflow.lambda.service.impl.As2ServiceImpl;
import com.windingflow.lambda.util.Base64Util;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.jboss.logging.Logger;

import jakarta.inject.Inject;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import java.util.Objects;

/**
 * @author xiaojunfeng
 * @description
 * @date 2023/2/21
 */
@ApplicationScoped
@Slf4j
public class As2Lambda extends AbstractLambda {

    public As2Lambda() {
        super();
        this.prefix = "as2";
    }


    private static final Logger LOGGER = Logger.getLogger(As2CertLambda.class);

    @Inject
    As2ServiceImpl as2Service;

    @SneakyThrows
    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent request, Context context) {
        Map<String, String> query = request.getQueryStringParameters();
        LOGGER.info(String.format("[%s] Processed data", request));

        String httpMethod = request.getHttpMethod();

        Map<String, String> pathParameters = request.getPathParameters();

        String body = null;

        String path = request.getPath();

        String responseBody;

        BaseResponse response = BaseResponse.defaultRes();

        try {
            super.validateAndVerify(request, context);
            switch (httpMethod) {
                case "POST" -> {
                    body = Base64Util.parseBody(request.getBody());
                    if (ADD.equals(path)) {
                        saveAs2(body);
                    }
                }
                case "PUT" -> {
                    body = Base64Util.parseBody(request.getBody());
                    As2 updateDto = objectMapper.readValue(body, As2.class);
                    As2 dbAs2 = as2Service.getByTenantIdAndAs2Id(REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getTenantId(), updateDto.getAs2Id());
                    Assert.isTrue(dbAs2 != null && Objects.equals(dbAs2.getTenantId(), REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getTenantId()), StatusCode.NO_PERMISSION);
                    Assert.isTrue(Objects.equals(dbAs2.getAppId(), REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getAppId()), StatusCode.NO_PERMISSION);
                    BeanUtil.copyProperties(updateDto, dbAs2, CopyOptions.create().ignoreNullValue());
                    dbAs2.setGmtModified(DateUtil.parse(DateUtil.now()));
                    as2Service.update(new DynamodbWrapper<As2>().eq("tenantId", REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getTenantId())
                            .eq("as2Id", dbAs2.getAs2Id()), dbAs2);
                }
                case "GET" -> {
                    if (PAGE.equals(path)) {
                        String queryBody = new String(Base64.getDecoder().decode(URLDecoder.decode(query.get("req"), StandardCharsets.UTF_8)));
                        As2QueryReq req = GSON.fromJson(queryBody, As2QueryReq.class);
                        req.setTenantId(REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getTenantId());
                        req.setAppId(REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getAppId());
                        Page<As2> as2 = as2Service.pageQuery(req);
                        response.success(as2);
                    } else {
                        String as2Id = query.get("as2Id");
                        As2 result = as2Service.getByTenantIdAndAs2Id(REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getTenantId(), as2Id);
                        response.success(result);
                    }
                }
                default -> {
                }
            }
        } catch (AS2Exception as2Exception) {
            response.error(as2Exception.getCode());
            log.error("As2Lambda occurs AS2Exception:", as2Exception);
        } catch (Exception e) {
            response.error("9999", e.getMessage());
            log.error("As2CertLambda occurs AS2Exception:", e);
        }finally {
            try {
                responseBody = objectMapper.writeValueAsString(response);
            } catch (JsonProcessingException e) {
                throw new RuntimeException(e);
            }
        }
        return new APIGatewayProxyResponseEvent().withBody(responseBody).withStatusCode(200);

    }

    private void saveAs2(String body) throws JsonProcessingException {
        As2 as2 = objectMapper.readValue(body, As2.class);
        as2.setTenantId(REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getTenantId());
        as2.setAppId(REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getAppId());
        as2.setUid(REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getUid());
        As2 dbAs2 = as2Service.getByTenantIdAndAs2Id(REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getTenantId(), as2.getAs2Id());
        Assert.isTrue(dbAs2 == null, StatusCode.AS2_ALREADY_EXISTS);
        as2.setGmtCreate(DateUtil.parse(DateUtil.now()));
        as2.setGmtModified(DateUtil.parse(DateUtil.now()));
        as2Service.save(as2);
    }
}
