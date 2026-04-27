package com.windingflow.lambda.handler;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.windingflow.lambda.common.model.StatusCode;
import com.windingflow.lambda.pojo.dto.BaseResponse;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Named;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

import jakarta.inject.Inject;
import org.apache.commons.lang3.StringUtils;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author xiaojunfeng
 * @description
 * @date 2023/4/27
 */
@Named("As2ManageLambda")
@Slf4j
public class As2ManageLambda implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent>, BaseLambda {

    @Inject
    Instance<AbstractLambda> services;

    @ConfigProperty(name = "manage.api.request.prefix")
    String prefix;

    private final Map<String, AbstractLambda> serviceLambdaMap = new HashMap<>();

    private final Pattern PATTERN = Pattern.compile("^/([^/]+)/");

    public void init() {
        services.forEach(service -> serviceLambdaMap.put(service.getPrefix(), service));
    }

    @SneakyThrows
    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent input, Context context) {
        this.init();
        String path = input.getPath();
        String method = input.getHttpMethod();
        if (method.equalsIgnoreCase("OPTIONS")) {
            BaseResponse response = BaseResponse.defaultRes();
            return new APIGatewayProxyResponseEvent().withBody(objectMapper.writeValueAsString(response)).withStatusCode(200).withHeaders(generateCorsMap());
        }
        log.info("path:{}", path);
        if (StringUtils.isNotEmpty(prefix)) {
            path = StringUtils.removeStart(path, prefix);
        }
        Matcher matcher = PATTERN.matcher(path);
        if (matcher.find()) {
            String output = matcher.group(1);
            input.setPath(path.replaceFirst("^/([^/]+)/", ""));
            APIGatewayProxyResponseEvent result = serviceLambdaMap.get(output).handleRequest(input, context);
            return result.withHeaders(generateCorsMap());
        }
        BaseResponse response = BaseResponse.defaultRes();
        response.error(StatusCode.NO_SUCH_FIELD);
        return new APIGatewayProxyResponseEvent().withBody(objectMapper.writeValueAsString(response)).withStatusCode(200).withHeaders(generateCorsMap());
    }

    private static Map<String, String> generateCorsMap() {
        Map<String, String> headers = new HashMap<>();
        headers.put("Access-Control-Allow-Origin", "*");
        // 添加所有AS2相关的Header以及前端可能需要的Header
        headers.put("Access-Control-Allow-Headers", 
            "Origin, X-Requested-With, Content-Type, Accept, Authorization, " +
            "appId, Appid, appid, " +
            "AS2-Version, AS2-From, AS2-To, Content-Disposition, " +
            "Content-Transfer-Encoding, Disposition-Notification-To, " +
            "Disposition-Notification-Options, File-Name, Message-ID, Date, " +
            "X-Amz-Date, X-Amz-Security-Token, X-Api-Key");
        headers.put("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        headers.put("Access-Control-Max-Age", "86400"); // 缓存24小时
        headers.put("Access-Control-Allow-Credentials", "true");
        return headers;
    }

    public static void main(String[] args) {
        //String json = "{\"limit\":\"1\"}";
        //String json = "{\"code\":\"753\",\"limit\":\"1\"}";
        //String json = "{\"bucketName\":\"ediparser\",\"key\":\"AWSDynamoDB/01699966708072-40d17416/data/vx44glcodu75nak3cm4e6w4fhm.json.gz\"}";
        //String json = "{\"id\":\"8efd4afe-bff4-4fbd-8be6-96cb482574ed\",\"limit\":\"1\"}";
        //String json = "{\"myAs2Id\":\"VendorISAID\",\"limit\":\"10\"}";
        //String json = "{\"status\":\"60\",\"limit\":\"1\"}";
        String json = "{\"status\":\"60\",\"limit\":\"10\"}";

        String output = URLEncoder.encode(Base64.getEncoder().encodeToString(json.getBytes()), StandardCharsets.UTF_8);
        System.out.println(output);
        output = URLDecoder.decode(output, StandardCharsets.UTF_8);
        System.out.println(new String(Base64.getDecoder().decode(output)));

        String output2 = URLDecoder.decode("eyJsaW1pdCI6MSwicGFnZSI6MSwic2l6ZSI6MTAsImlkIjoiIDhlZmQ0YWZlLWJmZjQtNGZiZC04YmU2LTk2Y2I0ODI1NzRlZyJ9", StandardCharsets.UTF_8);
        System.out.println(new String(Base64.getDecoder().decode(output2)));

        String output3 = Base64.getEncoder().encodeToString(json.getBytes());
        System.out.println("Base64 Encode is:" + output3);
    }

}
