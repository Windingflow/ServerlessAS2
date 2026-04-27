package com.windingflow.lambda.handler;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.windingflow.lambda.pojo.TrackLog;
import com.windingflow.lambda.pojo.dto.BaseResponse;
import com.windingflow.lambda.pojo.dto.Page;
import com.windingflow.lambda.pojo.dto.TrackLogQueryReq;
import com.windingflow.lambda.service.impl.TrackLogServiceImpl;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jboss.logging.Logger;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

/**
 * @author xiaojunfeng
 * @description
 * @date 2023/2/21
 */
@ApplicationScoped
@Slf4j
public class TrackLogLambda extends AbstractLambda {

    public TrackLogLambda() {
        super();
        this.prefix = "trackLog";
    }

    private static final Logger LOGGER = Logger.getLogger(TrackLogLambda.class);

    @Inject
    TrackLogServiceImpl trackLogService;


    @SneakyThrows
    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent request, Context context) {
        Map<String, String> query = request.getQueryStringParameters();
        LOGGER.info(String.format("[%s] Processed data", request));

        String httpMethod = request.getHttpMethod();

        String path = request.getPath();

        String responseBody;

        BaseResponse response = BaseResponse.defaultRes();

        try {
            super.validateAndVerify(request, context);
            if (httpMethod.equals("GET")) {
                if (PAGE.equals(path)) {
                    String queryBody = new String(Base64.getDecoder().decode(URLDecoder.decode(query.get("req"), StandardCharsets.UTF_8)));
                    TrackLogQueryReq req = GSON.fromJson(queryBody, TrackLogQueryReq.class);
                    req.setTenantId(REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getTenantId());
                    req.setAppId(REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getAppId());
                    if (StringUtils.isNotEmpty(req.getId())) {
                        Page<TrackLog> trackLogs = trackLogService.queryById(req);
                        response.success(trackLogs);
                    } else if (StringUtils.isNotEmpty(req.getMyAs2Id())) {
                        req.setAppIdAndMyAs2Id(req.getAppId() + "#" + req.getMyAs2Id());
                        Page<TrackLog> trackLogs = trackLogService.pageQueryByMyAs2Id(req);
                        response.success(trackLogs);
                    } else if (req.getStatus() != null) {
                        req.setAppIdAndStatus(req.getAppId() + "#" + req.getStatus());
                        Page<TrackLog> trackLogs = trackLogService.pageQueryByAppIdAndStatusAndTime(req);
                        response.success(trackLogs);
                    } else {
                        Page<TrackLog> partners = trackLogService.pageQuery(req);
                        response.success(partners);
                    }
                }
            }
        } catch (Exception e) {
            response.error("9999", e.getMessage());
            log.error("TrackLogLambda occurs AS2Exception:", e);
        } finally {
            try {
                responseBody = objectMapper.writeValueAsString(response);
            } catch (JsonProcessingException e) {
                throw new RuntimeException(e);
            }
        }
        return new APIGatewayProxyResponseEvent().withBody(responseBody).withStatusCode(200);
    }

}
