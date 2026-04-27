package com.windingflow.lambda.handler;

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
import com.windingflow.lambda.pojo.Cert;
import com.windingflow.lambda.pojo.Partner;
import com.windingflow.lambda.pojo.dto.BaseResponse;
import com.windingflow.lambda.pojo.dto.CertDTO;
import com.windingflow.lambda.pojo.dto.CertQueryReq;
import com.windingflow.lambda.pojo.dto.Page;
import com.windingflow.lambda.service.impl.CertServiceImpl;
import com.windingflow.lambda.service.impl.PartnerServiceImpl;
import com.windingflow.lambda.util.Base64Util;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.bouncycastle.operator.OperatorCreationException;
import org.jboss.logging.Logger;
import org.openas2.util.RandomUtil;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;
import java.util.*;

/**
 * @author xiaojunfeng
 * @description
 * @date 2023/2/21
 */
@ApplicationScoped
@Slf4j
public class As2CertLambda extends AbstractLambda {
    public As2CertLambda() {
        super();
        this.prefix = "cert";
    }

    private static final Logger LOGGER = Logger.getLogger(As2CertLambda.class);

    @Inject
    CertServiceImpl certService;

    @Inject
    AwsS3Component awsS3Component;

    @Inject
    PartnerServiceImpl partnerService;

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
                        save(body);
                    }
                }
                case "PUT" -> {
                    body = Base64Util.parseBody(request.getBody());
                    updateCert(pathParameters, body);
                }
                case "GET" -> {
                    if (PAGE.equals(path)) {
                        String queryBody = new String(Base64.getDecoder().decode(URLDecoder.decode(query.get("req"), StandardCharsets.UTF_8)));
                        CertQueryReq req = GSON.fromJson(queryBody, CertQueryReq.class);
                        log.info("tenantId is {}", REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getTenantId());
                        log.info("appId is {}", REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getAppId());
                        req.setTenantId(REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getTenantId());
                        req.setAppId(REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getAppId());
                        Page<Cert> certs = certService.pageQuery(req);
                        response.success(certs);
                    } else if (path.endsWith("/ca")) {
                        // 获取CA证书的端点，格式: /cert/ca?myAs2Id=xxx&partnerAs2Id=xxx
                        String myAs2Id = query.get("myAs2Id");
                        String partnerAs2Id = query.get("partnerAs2Id");
                        generateCACertificate(myAs2Id, partnerAs2Id, query, response);
                    } else if (path.endsWith("/crt")) {
                        // 获取CRT格式证书的端点，格式: /cert/crt?myAs2Id=xxx&partnerAs2Id=xxx
                        String myAs2Id = query.get("myAs2Id");
                        String partnerAs2Id = query.get("partnerAs2Id");
                        generateCRTCertificate(myAs2Id, partnerAs2Id, query, response);
                    } else if (path.endsWith("/p12")) {
                        // 获取P12格式证书的端点，格式: /cert/p12?myAs2Id=xxx&partnerAs2Id=xxx
                        String myAs2Id = query.get("myAs2Id");
                        String partnerAs2Id = query.get("partnerAs2Id");
                        generateP12Certificate(myAs2Id, partnerAs2Id, query, response);
                    } else {
                        String myAs2Id = query.get("myAs2Id");
                        String partnerAs2Id = query.get("partnerAs2Id");
                        Cert cert = certService.getCertByAs2Id(myAs2Id, partnerAs2Id);
                        response.success(cert);
                    }
                }
                default -> {
                }
            }
        } catch (AS2Exception as2Exception) {
            response.error(as2Exception.getCode());
            log.error("As2CertLambda occurs AS2Exception:", as2Exception);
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
        Map<String, String> headers = new HashMap<>();
        headers.put("Access-Control-Allow-Origin", "*");
        headers.put("Access-Control-Allow-Headers", "Content-Type,X-Amz-Date,Authorization,X-Api-Key,X-Amz-Security-Token");
        headers.put("Access-Control-Allow-Methods", "GET,POST,PUT,DELETE,OPTIONS");
        headers.put("Content-Type", "application/json");

        return new APIGatewayProxyResponseEvent()
                .withBody(responseBody)
                .withStatusCode(200)
                .withHeaders(headers);
    }

    private void importCert(CertDTO saveDto) throws IOException, CertificateException, KeyStoreException, NoSuchAlgorithmException {
        Cert cert = certService.getCertByAs2Id(saveDto.getMyAs2Id(), saveDto.getPartnerAs2Id());
        Assert.isTrue(cert == null, StatusCode.OBJECT_ALREADY_EXISTS);
        cert = Cert.importAndParse(saveDto.getTenantId(), saveDto.getMyAs2Id(), saveDto.getPartnerAs2Id(),
                saveDto.getPrivateKeyAlias(), saveDto.getPassword(), saveDto.getImportCertBase64());
        // export publicKey and store in s3
        composeCert(cert, saveDto);
    }

    private void composeCert(Cert cert, CertDTO saveDto) throws IOException, CertificateException, KeyStoreException, NoSuchAlgorithmException {
        byte[] publicKey = cert.exportPublicKey();
        cert.setTenantId(REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getTenantId());
        cert.setAppId(REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getAppId());
        cert.setUid(REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getUid());
        String key = "private/" +
                cert.getTenantId() +
                "/" +
                cert.getPartnerAs2Id() +
                "/" +
                cert.getMyAs2Id() +
                "/" +
                "cert" +
                "/" +
                cert.getMyAs2Id() + "-" + cert.getPartnerAs2Id() + ".cer";
        awsS3Component.putObject(awsS3Component.getInBucket(), key,
                new ByteArrayInputStream(publicKey), "text/plain");

        cert.setBucketName(awsS3Component.getInBucket());
        cert.setPublicKeyCertUrl(key);
        // save entry to p12 certificate
        if (StringUtils.isNotEmpty(saveDto.getAlias())) {
            cert.setPartnerAlias(saveDto.getAlias());
            if (StringUtils.isNotEmpty(saveDto.getCertificate())) {
                cert.setEntry(saveDto.getAlias(), new ByteArrayInputStream(Base64.getDecoder().decode(saveDto.getCertificate())));
            }
        }
        // convert keyStore to p12Cert
        cert.convertKeyStore();
        cert.setGmtCreate(DateUtil.parse(DateUtil.now()));
        cert.setGmtModified(DateUtil.parse(DateUtil.now()));
        certService.save(cert);
    }

    private void updateCert(Map<String, String> pathParameters, String body) throws KeyStoreException, CertificateException, IOException, NoSuchAlgorithmException {
        CertDTO updateDto = objectMapper.readValue(body, CertDTO.class);
        updateDto.cleanBase64();
        if (StringUtils.isEmpty(updateDto.getAlias()) && StringUtils.isNotEmpty(updateDto.getPartnerAs2Id())) {
            Partner partner = partnerService.getByTenantIdAndAs2Id(REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getTenantId(), updateDto.getPartnerAs2Id());
            if (partner != null) {
                updateDto.setAlias(partner.getAs2Alias());
            }
        }
        Cert dbCert = certService.getCertByAs2Id(updateDto.getMyAs2Id(), updateDto.getPartnerAs2Id());
        Assert.isTrue(dbCert != null, StatusCode.AS2_CERT_NOT_EXISTS);
        Assert.isTrue(Objects.equals(dbCert.getTenantId(), REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getTenantId()), StatusCode.NO_PERMISSION);
        Assert.isTrue(Objects.equals(dbCert.getAppId(), REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getAppId()), StatusCode.NO_PERMISSION);
        updateDto.setTenantId(REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getTenantId());
        if (StringUtils.isNotEmpty(updateDto.getCertificate())) {
            // add alias to p12Cert
            if (StringUtils.isNotEmpty(dbCert.getPartnerAlias())) {
                dbCert.removeEntry(dbCert.getPartnerAlias());
                dbCert.setEntry(updateDto.getAlias(), new ByteArrayInputStream(Base64.getDecoder().decode(updateDto.getCertificate())));
                dbCert.setPartnerAlias(updateDto.getAlias());
            } else {
                dbCert.setEntry(updateDto.getAlias(), new ByteArrayInputStream(Base64.getDecoder().decode(updateDto.getCertificate())));
            }
        }
        // convert keyStore to p12Cert
        dbCert.convertKeyStore();
        dbCert.setGmtModified(DateUtil.parse(DateUtil.now()));
        certService.update(new DynamodbWrapper<Cert>().eq("myAs2Id", dbCert.getMyAs2Id())
                .eq("partnerAs2Id", dbCert.getPartnerAs2Id()), dbCert);
    }

    private void save(String body) throws NoSuchAlgorithmException, CertificateException, OperatorCreationException, KeyStoreException, IOException {
        CertDTO saveDto = objectMapper.readValue(body, CertDTO.class);
        saveDto.cleanBase64();
        if (StringUtils.isEmpty(saveDto.getAlias()) && StringUtils.isNotEmpty(saveDto.getPartnerAs2Id())) {
            Partner partner = partnerService.getByTenantIdAndAs2Id(REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getTenantId(), saveDto.getPartnerAs2Id());
            if (partner != null) {
                saveDto.setAlias(partner.getAs2Alias());
            }
        }
        saveDto.setTenantId(REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getTenantId());
        if (StringUtils.isNotEmpty(saveDto.getImportCertBase64())) {
            importCert(saveDto);
        } else {
            saveCert(saveDto);
        }
    }

    private void saveCert(CertDTO saveDto) throws NoSuchAlgorithmException, CertificateException, OperatorCreationException, KeyStoreException, IOException {
        Cert cert = certService.getCertByAs2Id(saveDto.getMyAs2Id(), saveDto.getPartnerAs2Id());
        Assert.isTrue(cert == null, StatusCode.OBJECT_ALREADY_EXISTS);
        cert = Cert.init(saveDto.getTenantId(), saveDto.getMyAs2Id(), saveDto.getPartnerAs2Id(),
                saveDto.getPrivateKeyAlias(), saveDto.getPassword() == null ? RandomUtil.getRandomGenerator().longs().limit(6).toString() : saveDto.getPassword());
        // export publicKey and store in s3
        composeCert(cert, saveDto);
    }

    /**
     * 生成CA证书
     *
     * @param myAs2Id      我方AS2 ID
     * @param partnerAs2Id 合作伙伴AS2 ID
     * @param query        查询参数
     * @param response     响应对象
     */
    private void generateCACertificate(String myAs2Id, String partnerAs2Id, Map<String, String> query, BaseResponse response) {
        try {
            // 参数验证
            Assert.isTrue(StringUtils.isNotEmpty(myAs2Id), "myAs2Id parameter is required");
            Assert.isTrue(StringUtils.isNotEmpty(partnerAs2Id), "partnerAs2Id parameter is required");

            // 获取证书
            Cert cert = certService.getCertByAs2Id(myAs2Id, partnerAs2Id);
            Assert.isTrue(cert != null, StatusCode.AS2_CERT_NOT_EXISTS);

            // 权限验证
            Assert.isTrue(Objects.equals(cert.getTenantId(), REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getTenantId()), StatusCode.NO_PERMISSION);
            Assert.isTrue(Objects.equals(cert.getAppId(), REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getAppId()), StatusCode.NO_PERMISSION);

            // 从查询参数获取可选的CA证书配置
            String caSubject = query.get("caSubject");
            String validityYearsStr = query.get("validityYears");
            String includeAllCertsStr = query.get("includeAllCertificates");

            Integer validityYears = null;
            if (StringUtils.isNotEmpty(validityYearsStr)) {
                try {
                    validityYears = Integer.parseInt(validityYearsStr);
                    Assert.isTrue(validityYears > 0 && validityYears <= 30, "validityYears must be between 1 and 30");
                } catch (NumberFormatException e) {
                    throw new AS2Exception(StatusCode.UNKNOWN_EXCEPTION);
                }
            }

            // 是否包含KeyStore中的所有证书
            boolean includeAllCertificates = "true".equalsIgnoreCase(includeAllCertsStr);

            // 生成CA证书包
            Cert.CertificateBundle certBundle = cert.convertToCAcertificateBundle(caSubject, validityYears, includeAllCertificates);

            // 构建响应数据
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("myAs2Id", myAs2Id);
            responseData.put("partnerAs2Id", partnerAs2Id);
            responseData.put("caCertificate", certBundle.getCaCertificatePEM());
            responseData.put("caCertificateBase64", certBundle.getCaCertificateBase64());
            responseData.put("format", "PEM");
            responseData.put("type", "CA Certificate");
            responseData.put("generatedAt", DateUtil.now());

            // 如果包含所有证书，则添加相关信息
            if (includeAllCertificates && certBundle.getAllCertificates() != null) {
                responseData.put("allCertificates", certBundle.getAllCertificates());
                responseData.put("certificateChain", certBundle.getCertificateChainPEM());
                responseData.put("certificateCount", certBundle.getAllCertificates().size());

                // 添加证书别名列表
                Set<String> aliases = certBundle.getAllCertificates().keySet();
                responseData.put("certificateAliases", aliases);
            }

            response.success(responseData);

        } catch (AS2Exception e) {
            log.error("Generate CA certificate failed with AS2Exception: ", e);
            throw e;
        } catch (Exception e) {
            log.error("Generate CA certificate failed with Exception: ", e);
            throw new AS2Exception(StatusCode.UNKNOWN_EXCEPTION.args("Failed to generate CA certificate: " + e.getMessage()));
        }
    }

    /**
     * 生成CRT格式证书
     *
     * @param myAs2Id      我方AS2 ID
     * @param partnerAs2Id 合作伙伴AS2 ID
     * @param query        查询参数
     * @param response     响应对象
     */
    private void generateCRTCertificate(String myAs2Id, String partnerAs2Id, Map<String, String> query, BaseResponse response) {
        try {
            // 参数验证
            Assert.isTrue(StringUtils.isNotEmpty(myAs2Id), "myAs2Id parameter is required");
            Assert.isTrue(StringUtils.isNotEmpty(partnerAs2Id), "partnerAs2Id parameter is required");

            // 获取证书
            Cert cert = certService.getCertByAs2Id(myAs2Id, partnerAs2Id);
            Assert.isTrue(cert != null, StatusCode.AS2_CERT_NOT_EXISTS);

            // 权限验证
            Assert.isTrue(Objects.equals(cert.getTenantId(), REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getTenantId()), StatusCode.NO_PERMISSION);
            Assert.isTrue(Objects.equals(cert.getAppId(), REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getAppId()), StatusCode.NO_PERMISSION);

            // 从查询参数获取配置
            String alias = query.get("alias");
            String certType = query.get("certType"); // "ca" 或 "cert"
            String caSubject = query.get("caSubject");
            String validityYearsStr = query.get("validityYears");
            String includeAllCertsStr = query.get("includeAllCertificates");

            Integer validityYears = null;
            if (StringUtils.isNotEmpty(validityYearsStr)) {
                try {
                    validityYears = Integer.parseInt(validityYearsStr);
                    Assert.isTrue(validityYears > 0 && validityYears <= 30, "validityYears must be between 1 and 30");
                } catch (NumberFormatException e) {
                    throw new AS2Exception(StatusCode.UNKNOWN_EXCEPTION);
                }
            }

            boolean includeAllCertificates = "true".equalsIgnoreCase(includeAllCertsStr);

            byte[] crtData;
            String certificateType;

            // 根据certType参数决定生成什么类型的证书
            if ("ca".equalsIgnoreCase(certType)) {
                // 生成CA证书的CRT格式
                crtData = cert.generateCACertificateCRT(caSubject, validityYears);
                certificateType = "CA Certificate (CRT)";
            } else {
                // 生成普通证书的CRT格式
                crtData = cert.generateCRTCertificate(alias);
                certificateType = "Certificate (CRT)";
            }

            // 将CRT数据转换为Base64字符串
            String crtBase64 = Base64.getEncoder().encodeToString(crtData);

            // 构建响应数据
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("myAs2Id", myAs2Id);
            responseData.put("partnerAs2Id", partnerAs2Id);
            responseData.put("crtCertificateBase64", crtBase64);
            responseData.put("format", "CRT (DER)");
            responseData.put("type", certificateType);
            responseData.put("alias", alias != null ? alias : cert.getPrivateKeyAlias());
            responseData.put("generatedAt", DateUtil.now());

            // 如果需要包含所有证书的CRT格式
            if (includeAllCertificates) {
                Map<String, byte[]> allCertsCRT = cert.getAllCertificatesCRT();
                Map<String, String> allCertsBase64 = new HashMap<>();

                for (Map.Entry<String, byte[]> entry : allCertsCRT.entrySet()) {
                    String certBase64 = Base64.getEncoder().encodeToString(entry.getValue());
                    allCertsBase64.put(entry.getKey(), certBase64);
                }

                responseData.put("allCertificatesCRT", allCertsBase64);
                responseData.put("certificateCount", allCertsCRT.size());
                responseData.put("certificateAliases", allCertsCRT.keySet());
            }

            response.success(responseData);

        } catch (AS2Exception e) {
            log.error("Generate CRT certificate failed with AS2Exception: ", e);
            throw e;
        } catch (Exception e) {
            log.error("Generate CRT certificate failed with Exception: ", e);
            throw new AS2Exception(StatusCode.UNKNOWN_EXCEPTION.args("Failed to generate CRT certificate: " + e.getMessage()));
        }
    }

    /**
     * 生成P12格式证书
     *
     * @param myAs2Id      我方AS2 ID
     * @param partnerAs2Id 合作伙伴AS2 ID
     * @param query        查询参数
     * @param response     响应对象
     */
    private void generateP12Certificate(String myAs2Id, String partnerAs2Id, Map<String, String> query, BaseResponse response) {
        try {
            // 参数验证
            Assert.isTrue(StringUtils.isNotEmpty(myAs2Id), "myAs2Id parameter is required");
            Assert.isTrue(StringUtils.isNotEmpty(partnerAs2Id), "partnerAs2Id parameter is required");

            // 获取证书
            Cert cert = certService.getCertByAs2Id(myAs2Id, partnerAs2Id);
            Assert.isTrue(cert != null, StatusCode.AS2_CERT_NOT_EXISTS);

            // 权限验证
            Assert.isTrue(Objects.equals(cert.getTenantId(), REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getTenantId()), StatusCode.NO_PERMISSION);
            Assert.isTrue(Objects.equals(cert.getAppId(), REQUEST_AUTHENTICATION_THREAD_LOCAL.get().getAppId()), StatusCode.NO_PERMISSION);

            // 从查询参数获取配置
            String alias = query.get("alias");
            String exportPassword = query.get("exportPassword");
            String downloadType = query.get("downloadType"); // "full" 或 "single"

            byte[] p12Data;
            String filename;

            if ("single".equalsIgnoreCase(downloadType) && StringUtils.isNotEmpty(alias)) {
                // 导出单个证书
                p12Data = cert.exportP12Certificate(alias, exportPassword);
                filename = myAs2Id + "_" + partnerAs2Id + "_" + alias + ".p12";
            } else {
                // 导出完整的KeyStore
                p12Data = cert.exportP12KeyStore();
                filename = myAs2Id + "_" + partnerAs2Id + "_keystore.p12";
            }

            // 将P12数据转换为Base64字符串
            String p12Base64 = Base64.getEncoder().encodeToString(p12Data);

            // 构建响应数据 - 只包含必要的导出信息，不暴露敏感数据
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("p12Cert", p12Base64);
            responseData.put("filename", filename);
            responseData.put("contentType", "application/x-pkcs12");
            responseData.put("size", p12Data.length);

            response.success(responseData);

        } catch (AS2Exception e) {
            log.error("Generate P12 certificate failed with AS2Exception: ", e);
            throw e;
        } catch (Exception e) {
            log.error("Generate P12 certificate failed with Exception: ", e);
            throw new AS2Exception(StatusCode.UNKNOWN_EXCEPTION.args("Failed to generate P12 certificate: " + e.getMessage()));
        }
    }

}
