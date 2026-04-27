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
import com.windingflow.lambda.pojo.Partnership;
import com.windingflow.lambda.pojo.dto.BaseResponse;
import com.windingflow.lambda.pojo.dto.Page;
import com.windingflow.lambda.pojo.dto.PartnershipQueryReq;
import com.windingflow.lambda.service.impl.PartnershipServiceImpl;
import com.windingflow.lambda.util.Base64Util;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.jboss.logging.Logger;
import org.springframework.util.StringUtils;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Date;
import java.util.Map;
import java.util.Objects;

/**
 * @author xiaojunfeng
 * @description
 * @date 2023/2/21
 */
@ApplicationScoped
@Slf4j
public class As2PartnershipLambda extends AbstractLambda {

    public As2PartnershipLambda() {
        super();
        this.prefix = "partnership";
    }

    private static final Logger LOGGER = Logger.getLogger(As2CertLambda.class);

    @Inject
    PartnershipServiceImpl partnershipService;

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
                    if (ADD.equals(path)) {
                        body = Base64Util.parseBody(request.getBody());
                        savePartnership(body);
                    }
                }
                case "PUT" -> {
                    body = Base64Util.parseBody(request.getBody());
                    updatePartnership(body);
                }
                case "GET" -> {
                    if (PAGE.equals(path)) {
                        String queryBody = new String(Base64.getDecoder().decode(URLDecoder.decode(query.get("req"), StandardCharsets.UTF_8)));
                        PartnershipQueryReq req = GSON.fromJson(queryBody, PartnershipQueryReq.class);
                        req.setTenantId(REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getTenantId());
                        req.setAppId(REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getAppId());
                        Page<Partnership> partnershipPage;
                        if (StringUtils.hasLength(req.getMyAs2Id())) {
                            partnershipPage = partnershipService.pageQueryByAs2Id(req);
                        } else if (StringUtils.hasLength(req.getPartnerAs2Id())) {
                            partnershipPage = partnershipService.pageQueryByPartnerAs2Id(req);
                        } else {
                            partnershipPage = partnershipService.pageQuery(req);
                        }
                        response.success(partnershipPage);
                    } else {
                        String myAs2Id = query.get("myAs2Id");
                        String partnerAs2Id = query.get("partnerAs2Id");
                        Partnership result = partnershipService.getPartnershipByAs2Id(myAs2Id, partnerAs2Id);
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
        } finally {
            try {
                responseBody = objectMapper.writeValueAsString(response);
            } catch (JsonProcessingException e) {
                throw new RuntimeException(e);
            }
        }
        return new APIGatewayProxyResponseEvent().withBody(responseBody).withStatusCode(200);

    }

    private void updatePartnership(String body) throws JsonProcessingException {
        Partnership updateDto = objectMapper.readValue(body, Partnership.class);
        Partnership dbPartnership = partnershipService.getPartnershipByAs2Id(updateDto.getMyAs2Id(), updateDto.getPartnerAs2Id());
        Assert.isTrue(dbPartnership != null && Objects.equals(dbPartnership.getTenantId(), REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getTenantId()), StatusCode.NO_PERMISSION);
        Assert.isTrue(Objects.equals(dbPartnership.getAppId(), REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getAppId()), StatusCode.NO_PERMISSION);
        BeanUtil.copyProperties(updateDto, dbPartnership, CopyOptions.create().ignoreNullValue());
        dbPartnership.setSign(dbPartnership.getSign().toUpperCase());
        dbPartnership.setAs2MdnOptions("signed-receipt-protocol=optional, pkcs7-signature; signed-receipt-micalg=optional, " + dbPartnership.getSign());
        dbPartnership.setGmtModified(DateUtil.parse(DateUtil.now()));
        partnershipService.update(new DynamodbWrapper<Partnership>().eq("myAs2Id", updateDto.getMyAs2Id())
                .eq("partnerAs2Id", updateDto.getPartnerAs2Id()), dbPartnership);
    }

    private void savePartnership(String body) throws JsonProcessingException {
        Partnership partnership = objectMapper.readValue(body, Partnership.class);
        partnership.setTenantId(REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getTenantId());
        partnership.setAppId(REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getAppId());
        partnership.setUid(REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getUid());
        Partnership dbPartnership = partnershipService.getPartnershipByAs2Id(partnership.getMyAs2Id(), partnership.getPartnerAs2Id());
        Assert.isTrue(dbPartnership == null, StatusCode.AS2_ALREADY_EXISTS);
        partnership.setGmtCreate(DateUtil.parse(DateUtil.now()));
        partnership.setGmtModified(DateUtil.parse(DateUtil.now()));
        partnership.setSign(partnership.getSign().toUpperCase());
        partnership.setAs2MdnOptions("signed-receipt-protocol=optional, pkcs7-signature; signed-receipt-micalg=optional, " + partnership.getSign());
        partnershipService.save(partnership);
    }
}
