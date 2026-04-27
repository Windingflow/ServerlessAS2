package com.windingflow.lambda.handler;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.windingflow.lambda.component.AwsS3Component;
import com.windingflow.lambda.pojo.TrackLog;
import com.windingflow.lambda.pojo.dto.BaseResponse;
import com.windingflow.lambda.pojo.dto.Page;
import com.windingflow.lambda.pojo.dto.S3TokenReq;
import com.windingflow.lambda.pojo.dto.TrackLogQueryReq;
import com.windingflow.lambda.service.impl.TrackLogServiceImpl;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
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
public class S3TokenLambda extends AbstractLambda {

    public S3TokenLambda() {
        super();
        this.prefix = "s3";
    }

    private static final Logger LOGGER = Logger.getLogger(S3TokenLambda.class);

    @Inject
    AwsS3Component awsS3Component;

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
                if ("preSignedUrl".equals(path)) {
                    String queryBody = new String(Base64.getDecoder().decode(URLDecoder.decode(query.get("req"), StandardCharsets.UTF_8)));
                    S3TokenReq req = GSON.fromJson(queryBody, S3TokenReq.class);
                    String preSignedUrl = awsS3Component.getPreSignedUrl(req.getBucketName(), req.getKey());
                    response.success(preSignedUrl);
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
