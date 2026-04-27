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
import com.windingflow.lambda.component.AwsS3Component;
import com.windingflow.lambda.pojo.Partner;
import com.windingflow.lambda.pojo.dto.BaseResponse;
import com.windingflow.lambda.pojo.dto.Page;
import com.windingflow.lambda.pojo.dto.PartnerQueryReq;
import com.windingflow.lambda.service.impl.PartnerServiceImpl;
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
public class As2PartnerLambda extends AbstractLambda {

    public As2PartnerLambda() {
        super();
        this.prefix = "partner";
    }

    private static final Logger LOGGER = Logger.getLogger(As2PartnerLambda.class);

    @Inject
    PartnerServiceImpl partnerService;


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
                case "POST":
                    if (ADD.equals(path)) {
                        body = Base64Util.parseBody(request.getBody());
                        savePartner(body);
                    }
                case "PUT":
                    body = Base64Util.parseBody(request.getBody());
                    Partner updateDto = objectMapper.readValue(body, Partner.class);
                    Partner dbPartner = partnerService.getByTenantIdAndAs2Id(REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getTenantId(), updateDto.getAs2Id());
                    Assert.isTrue(dbPartner != null && Objects.equals(dbPartner.getTenantId(), REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getTenantId()), StatusCode.NO_PERMISSION);
                    Assert.isTrue(Objects.equals(dbPartner.getAppId(), REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getAppId()), StatusCode.NO_PERMISSION);
                    BeanUtil.copyProperties(updateDto, dbPartner, CopyOptions.create().ignoreNullValue());
                    dbPartner.setGmtModified(DateUtil.parse(DateUtil.now()));
                    partnerService.update(new DynamodbWrapper<Partner>().eq("tenantId", REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getTenantId())
                            .eq("as2Id", dbPartner.getAs2Id()), dbPartner);
                    break;
                case "GET":
                    if (PAGE.equals(path)) {
                        String queryBody = new String(Base64.getDecoder().decode(URLDecoder.decode(query.get("req"), StandardCharsets.UTF_8)));
                        PartnerQueryReq req = GSON.fromJson(queryBody, PartnerQueryReq.class);
                        req.setTenantId(REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getTenantId());
                        req.setAppId(REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getAppId());
                        Page<Partner> partners = partnerService.pageQuery(req);
                        response.success(partners);
                    } else {
                        String as2Id = query.get("as2Id");
                        Partner result = partnerService.getByTenantIdAndAs2Id(REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getTenantId(), as2Id);
                        response.success(result);
                    }
                    break;
                default:
                    break;
            }
        } catch (AS2Exception e) {
            log.error("As2PartnerLambda occurs AS2Exception:", e);
            response.error(e.getCode());
        } catch (Exception e) {
            response.error("9999", e.getMessage());
            log.error("As2CertLambda occurs AS2Exception:", e);
        } finally {
            try {
                responseBody = objectMapper.writeValueAsString(response);
            } catch (JsonProcessingException e) {
                throw new RuntimeException(e);
            }
        }
        return new APIGatewayProxyResponseEvent().withBody(responseBody).withStatusCode(200);
    }

    private void savePartner(String body) throws JsonProcessingException {
        Partner partner = objectMapper.readValue(body, Partner.class);
        partner.setTenantId(REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getTenantId());
        partner.setAppId(REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getAppId());
        partner.setUid(REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getUid());
        Partner dbPartner = partnerService.getByTenantIdAndAs2Id(REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getTenantId(), partner.getAs2Id());
        Assert.isTrue(dbPartner == null, StatusCode.AS2_PARTNER_ALREADY_EXISTS);
        partner.setGmtCreate(DateUtil.parse(DateUtil.now()));
        partner.setGmtModified(DateUtil.parse(DateUtil.now()));
        partnerService.save(partner);
    }

}
