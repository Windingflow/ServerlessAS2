package com.windingflow.lambda.handler;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.windingflow.lambda.common.enums.AS2StatusEnum;
import com.windingflow.lambda.common.exception.AS2Exception;
import com.windingflow.lambda.common.model.StatusCode;
import com.windingflow.lambda.component.AwsS3Component;
import com.windingflow.lambda.pojo.Cert;
import com.windingflow.lambda.pojo.Partnership;
import com.windingflow.lambda.pojo.TrackLog;
import com.windingflow.lambda.pojo.dto.BaseResponse;
import com.windingflow.lambda.service.impl.CertServiceImpl;
import com.windingflow.lambda.service.impl.PartnershipServiceImpl;
import com.windingflow.lambda.service.impl.TrackLogServiceImpl;
import com.windingflow.lambda.util.IOUtil;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.openas2.OpenAS2Exception;
import org.openas2.Session;
import org.openas2.WrappedException;
import org.openas2.lib.helper.ICryptoHelper;
import org.openas2.message.*;
import org.openas2.params.CompositeParameters;
import org.openas2.params.InvalidParameterException;
import org.openas2.params.MessageParameters;
import org.openas2.params.ParameterParser;
import org.openas2.processor.sender.AS2SenderModule;
import org.openas2.processor.sender.HttpResponseException;
import org.openas2.util.Properties;
import org.openas2.util.*;

import javax.activation.DataHandler;
import javax.activation.FileDataSource;
import javax.mail.Header;
import javax.mail.MessagingException;
import javax.mail.internet.InternetHeaders;
import javax.mail.internet.MimeBodyPart;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;
import java.util.*;

/**
 * @author xiaojunfeng
 * @description
 * @date 2023/7/8
 */
@Slf4j
@ApplicationScoped
public class As2SenderLambda extends AbstractLambda {

    private Gson gson = new GsonBuilder().setPrettyPrinting().create();

    @Inject
    PartnershipServiceImpl partnershipService;

    @Inject
    CertServiceImpl certService;

    @Inject
    AwsS3Component awsS3Component;

    @Inject
    TrackLogServiceImpl trackLogService;

    public As2SenderLambda() {
        super();
        this.prefix = "send";
    }

    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent request, Context context) {
        String path = request.getPath();
        String httpMethod = request.getHttpMethod();
        String responseBody;
        BaseResponse response = BaseResponse.defaultRes();

        // 处理OPTIONS预检请求
        if ("OPTIONS".equalsIgnoreCase(httpMethod)) {
            try {
                responseBody = objectMapper.writeValueAsString(response);
                return new APIGatewayProxyResponseEvent()
                        .withBody(responseBody)
                        .withStatusCode(200)
                        .withHeaders(generateCorsMap());
            } catch (JsonProcessingException e) {
                throw new RuntimeException(e);
            }
        }

        try {
            // 不需要验证，因为AS2Sender通常是外部调用
            switch (httpMethod) {
                case "POST" -> {
                    if ("file".equals(path)) {
                        return handleFileSend(request, context);
                    }
                }
                case "GET" -> {
                    if ("status".equals(path)) {
                        return handleStatusCheck(request, context);
                    }
                }
                default -> {
                }
            }
            response.error(StatusCode.NO_SUCH_FIELD);
        } catch (AS2Exception as2Exception) {
            response.error(as2Exception.getCode());
            log.error("As2SenderLambda occurs AS2Exception:", as2Exception);
        } catch (Exception e) {
            response.error("9999", e.getMessage());
            log.error("As2SenderLambda occurs Exception:", e);
        } finally {
            try {
                responseBody = objectMapper.writeValueAsString(response);
            } catch (JsonProcessingException e) {
                throw new RuntimeException(e);
            }
        }
        return new APIGatewayProxyResponseEvent().withBody(responseBody).withStatusCode(200).withHeaders(generateCorsMap());
    }

    private APIGatewayProxyResponseEvent handleFileSend(APIGatewayProxyRequestEvent request, Context context) {
        TrackLog trackLog = new TrackLog();
        trackLog.setId(UUID.randomUUID().toString());
        BaseResponse response = BaseResponse.defaultRes();
        String responseBody;

        try {
            // 获取headers
            // process headers to ignore uppercase or lowercase
            LinkedHashMap<String, String> headers = (LinkedHashMap<String, String>) request.getHeaders();
            log.info("headers is {}", headers);
            String fileName = (String) headers.get("File-Name");

            Partnership partnership = partnershipService.getPartnershipByAs2Id(
                    getValueIgnoreCase(headers, "AS2-From"), getValueIgnoreCase(headers, "AS2-To"));

            // fullfill tracklog data
            trackLog.setType(TrackLog.TYPE_SEND);
            trackLog.setAppId(partnership.getAppId());
            trackLog.setMyAs2Id(partnership.getMyAs2Id());
            trackLog.setPartnerAs2Id(partnership.getPartnerAs2Id());
            trackLog.setMyAs2Alias(partnership.getMyAs2Alias());
            trackLog.setPartnerAs2Alias(partnership.getPartnerAs2Alias());
            trackLog.setTenantId(partnership.getTenantId());
            trackLog.setStatus(AS2StatusEnum.WAIT_TO_ENCRYPT_EDI.getValue());

            // Build up AS2Message
            AS2Message msg = buildAs2Message(fileName, headers, partnership);

            // build up message data
            // 直接解码Base64格式的request body
            byte[] byteBody = request.getBody().getBytes();
            File tempFile = IOUtil.byte2File(byteBody, StringUtils.isNotEmpty(fileName) ? fileName : UUID.randomUUID() + ".edi");

            // save edi to S3
            String objectName = getFileName(partnership, ".edi");

            String key = "private/" +
                    partnership.getTenantId() +
                    "/" +
                    partnership.getMyAs2Id() +
                    "/" +
                    partnership.getPartnerAs2Id() +
                    "/" +
                    "inbox" +
                    "/" +
                    objectName;

            awsS3Component.putObject(awsS3Component.getOutBucket(), key,
                    new ByteArrayInputStream(byteBody), "text/plain");

            trackLog.setBucketName(awsS3Component.getOutBucket());
            trackLog.setEdiUrl(key);
            trackLog.setStatus(AS2StatusEnum.SAVE_ORIGIN_EDI_2_S3_SUCCESSFULLY.getValue());

            buildMessageData(msg, new FileDataSource(tempFile), "application/EDI-X12");
            log.info("headers={}", gson.toJson(headers));

            // Load Cert
            Cert cert = certService.getCertByAs2Id(getValueIgnoreCase(headers, "AS2-From"),
                    getValueIgnoreCase(headers, "AS2-To"));

            updatePartnership(partnership, msg);

            // generate msg to send
            MimeBodyPart securedData = encryptData(msg, cert);

            trackLog.setStatus(AS2StatusEnum.ENCRYPT_EDI_SUCCESSFULLY.getValue());

            String url = msg.getPartnership().getAttribute(org.openas2.partner.Partnership.PA_AS2_URL);
            CompositeParameters params = new CompositeParameters(false).add("msg", new MessageParameters(msg));
            url = ParameterParser.parse(url, params);

            msg.setOption("STATE", Message.MSG_STATE_SEND_START);
            log.info("Partnership is {}", partnership);
            log.info("Msg is {}", msg);
            sendMessage(url, msg, securedData, cert, trackLog, partnership);

            response.success("File sent successfully");

        } catch (AS2Exception as2Exception) {
            response.error(as2Exception.getCode());
            log.error("AS2 Exception occurred in handleFileSend: ", as2Exception);
            
            // 根据当前trackLog状态设置相应的错误状态
            Integer currentStatus = trackLog.getStatus();
            if (AS2StatusEnum.WAIT_TO_ENCRYPT_EDI.getValue().equals(currentStatus)) {
                trackLog.setStatus(AS2StatusEnum.AS2_EXCEPTION.getValue());
            } else if (AS2StatusEnum.SAVE_ORIGIN_EDI_2_S3_SUCCESSFULLY.getValue().equals(currentStatus)) {
                trackLog.setStatus(AS2StatusEnum.ENCRYPT_EDI_ERROR.getValue());
            } else if (AS2StatusEnum.ENCRYPT_EDI_SUCCESSFULLY.getValue().equals(currentStatus)) {
                // 如果已经加密成功，说明是在发送过程中出错，保持原有的发送失败状态
                if (!AS2StatusEnum.SEND_EDI_FAIL.getValue().equals(currentStatus)) {
                    trackLog.setStatus(AS2StatusEnum.SEND_EDI_FAIL.getValue());
                }
            }
            
            trackLog.setErrorMessage("AS2Exception: " + as2Exception.getMessage());
            
        } catch (HttpResponseException httpException) {
            response.error("HTTP_ERROR", httpException.getMessage());
            log.error("HTTP Response Exception occurred in handleFileSend: ", httpException);
            
            // HTTP响应异常说明是发送过程中的错误
            trackLog.setStatus(AS2StatusEnum.SEND_EDI_FAIL.getValue());
            trackLog.setErrorMessage("HttpResponseException: " + httpException.getMessage());
            
        } catch (OpenAS2Exception openAs2Exception) {
            response.error("AS2_OPEN_ERROR", openAs2Exception.getMessage());
            log.error("OpenAS2 Exception occurred in handleFileSend: ", openAs2Exception);
            
            // OpenAS2相关异常通常是加密或消息处理错误
            Integer currentStatus = trackLog.getStatus();
            if (AS2StatusEnum.SAVE_ORIGIN_EDI_2_S3_SUCCESSFULLY.getValue().equals(currentStatus) ||
                AS2StatusEnum.WAIT_TO_ENCRYPT_EDI.getValue().equals(currentStatus)) {
                trackLog.setStatus(AS2StatusEnum.ENCRYPT_EDI_ERROR.getValue());
            } else {
                trackLog.setStatus(AS2StatusEnum.OPEN_AS2_EXCEPTION.getValue());
            }
            
            trackLog.setErrorMessage("OpenAS2Exception: " + openAs2Exception.getMessage());
            
        } catch (MessagingException messagingException) {
            response.error("MESSAGING_ERROR", messagingException.getMessage());
            log.error("Messaging Exception occurred in handleFileSend: ", messagingException);
            
            // 消息处理异常通常是在构建消息或处理MDN时发生
            Integer currentStatus = trackLog.getStatus();
            if (AS2StatusEnum.ENCRYPT_EDI_SUCCESSFULLY.getValue().equals(currentStatus) ||
                AS2StatusEnum.SEND_EDI_SUCCESSFULLY.getValue().equals(currentStatus)) {
                trackLog.setStatus(AS2StatusEnum.DECRYPT_MDN_ERROR.getValue());
            } else {
                trackLog.setStatus(AS2StatusEnum.ENCRYPT_EDI_ERROR.getValue());
            }
            
            trackLog.setErrorMessage("MessagingException: " + messagingException.getMessage());
            
        } catch (Exception e) {
            response.error("9999", e.getMessage());
            log.error("Unexpected Exception occurred in handleFileSend: ", e);
            
            // 对于未知异常，根据当前状态设置合适的错误状态
            Integer currentStatus = trackLog.getStatus();
            if (currentStatus == null || AS2StatusEnum.WAIT_TO_ENCRYPT_EDI.getValue().equals(currentStatus)) {
                trackLog.setStatus(AS2StatusEnum.ERROR.getValue());
            } else if (AS2StatusEnum.SAVE_ORIGIN_EDI_2_S3_SUCCESSFULLY.getValue().equals(currentStatus)) {
                trackLog.setStatus(AS2StatusEnum.ENCRYPT_EDI_ERROR.getValue());
            } else if (AS2StatusEnum.ENCRYPT_EDI_SUCCESSFULLY.getValue().equals(currentStatus)) {
                trackLog.setStatus(AS2StatusEnum.SEND_EDI_FAIL.getValue());
            } else {
                // 保持当前状态，但确保有错误信息
                trackLog.setStatus(AS2StatusEnum.ERROR.getValue());
            }
            
            trackLog.setErrorMessage("Exception: " + e.getClass().getSimpleName() + " - " + e.getMessage());
            
        } finally {
            // 确保trackLog始终被保存
            try {
                trackLog.setGmtCreate(new Date());
                trackLog.setGmtModified(new Date());
                trackLogService.save(trackLog);
                log.info("TrackLog saved successfully with ID: {}, Status: {}", trackLog.getId(), trackLog.getStatus());
            } catch (Exception saveException) {
                log.error("Failed to save trackLog: ", saveException);
                // 即使保存失败也不影响响应返回
            }
            
            try {
                responseBody = objectMapper.writeValueAsString(response);
            } catch (JsonProcessingException e) {
                log.error("Failed to serialize response: ", e);
                throw new RuntimeException(e);
            }
        }
        return new APIGatewayProxyResponseEvent().withBody(responseBody).withStatusCode(200).withHeaders(generateCorsMap());
    }

    private APIGatewayProxyResponseEvent handleStatusCheck(APIGatewayProxyRequestEvent request, Context context) {
        BaseResponse response = BaseResponse.defaultRes();
        String responseBody;

        try {
            // 简单的状态检查
            response.success("AS2 Sender is running");
        } catch (Exception e) {
            response.error("9999", e.getMessage());
            log.error("Status check error: ", e);
        } finally {
            try {
                responseBody = objectMapper.writeValueAsString(response);
            } catch (JsonProcessingException e) {
                throw new RuntimeException(e);
            }
        }
        return new APIGatewayProxyResponseEvent().withBody(responseBody).withStatusCode(200).withHeaders(generateCorsMap());
    }

    private void updatePartnership(Partnership partnership, AS2Message msg) {
        msg.getPartnership().getReceiverIDs().putAll(partnership.generateMap(false));
        msg.getPartnership().getSenderIDs().putAll(partnership.generateMap(true));
    }

    private String getFileName(Partnership partnership, String suffix) {
        // TODO genenrate file name
        return partnership.getMyAs2Id() + "-" + System.currentTimeMillis() + "-" + partnership.getPartnerAs2Id() + suffix;
    }

    private MimeBodyPart encryptData(AS2Message msg, Cert cert) throws OpenAS2Exception {
        MimeBodyPart securedData;
        try {
            securedData = secure(msg, cert);
        } catch (Exception e) {
            msg.setLogMsg(org.openas2.logging.Log.getExceptionMsg(e));
            // Log significant msg state
            msg.setOption("STATE", Message.MSG_STATE_SEND_EXCEPTION);
            throw new OpenAS2Exception("Error setting up message for sending.", e);
        }
        return securedData;
    }

    private MimeBodyPart secure(AS2Message msg, Cert cert) throws Exception {
        MimeBodyPart dataBP = msg.getData();
        org.openas2.partner.Partnership partnership = msg.getPartnership();
        String contentTxfrEncoding = partnership.getAttribute(org.openas2.partner.Partnership.PA_CONTENT_TRANSFER_ENCODING);
        if (contentTxfrEncoding == null) {
            contentTxfrEncoding = Session.DEFAULT_CONTENT_TRANSFER_ENCODING;
        }
        boolean encrypt = partnership.getAttribute(org.openas2.partner.Partnership.PA_ENCRYPTION_ALGORITHM) != null;
        boolean sign = partnership.getAttribute(org.openas2.partner.Partnership.PA_SIGNATURE_ALGORITHM) != null;
        if (!sign) {
            calcAndStoreMic(msg, dataBP, (sign || encrypt));
        }
        String compressionType = msg.getPartnership().getAttribute("compression_type");
        boolean isCompress = false;
        if (compressionType != null && !"NONE".equalsIgnoreCase(compressionType)) {
            if (compressionType.equalsIgnoreCase(ICryptoHelper.COMPRESSION_ZLIB)) {
                isCompress = true;
            } else {
                throw new OpenAS2Exception("Unsupported compression type: " + compressionType);
            }
        }
        String compressionMode = msg.getPartnership().getAttribute("compression_mode");
        // Defaults to compressing the file
        boolean isCompressBeforeSign = true;
        // entire message before signingFSDSS-644
        // and encryption
        if (compressionMode != null && compressionMode.equalsIgnoreCase("compress-after-signing")) {
            isCompressBeforeSign = false;
        }
        if (isCompress && isCompressBeforeSign) {
            if (!sign && !encrypt) {
                // Add any additional headers since this will be the outermost Mime body part if
                // configured
                addCustomOuterMimeHeaders(msg, dataBP);
            }
            dataBP = AS2Util.getCryptoHelper().compress(msg, dataBP, compressionType, contentTxfrEncoding);
        }

        if (sign) {
            if (!encrypt && !(isCompress && !isCompressBeforeSign)) {
                addCustomOuterMimeHeaders(msg, dataBP);
            }
            calcAndStoreMic(msg, dataBP, (sign || encrypt));
            String x509_alias = (String) msg.getPartnership().getSenderIDs().get("x509Alias");
            X509Certificate senderCert = cert.getX509Certificate(x509_alias);
            PrivateKey senderKey = cert.getPrivateKey(x509_alias);
            String digest = partnership.getAttribute(org.openas2.partner.Partnership.PA_SIGNATURE_ALGORITHM);
            boolean isRemoveCmsAlgorithmProtectionAttr = "true".equalsIgnoreCase(partnership.getAttribute(org.openas2.partner.Partnership.PA_REMOVE_PROTECTION_ATTRIB));
            dataBP = AS2Util.getCryptoHelper().sign(dataBP, senderCert, senderKey, digest, contentTxfrEncoding, msg.getPartnership().isRenameDigestToOldName(), isRemoveCmsAlgorithmProtectionAttr);
        }
        if (isCompress && !isCompressBeforeSign) {
            if (!encrypt) {
                // Add any additional headers since this will be the outermost Mime body part if
                // configured
                addCustomOuterMimeHeaders(msg, dataBP);
            }
            dataBP = AS2Util.getCryptoHelper().compress(msg, dataBP, compressionType, contentTxfrEncoding);
        }
        // Encrypt the data if requested
        if (encrypt) {
            // Add any additional headers since this will be the outermost Mime body part if
            // configured
            addCustomOuterMimeHeaders(msg, dataBP);
            String algorithm = partnership.getAttribute(org.openas2.partner.Partnership.PA_ENCRYPTION_ALGORITHM);
            X509Certificate receiverCert = cert.getX509Certificate((String) msg.getPartnership().getReceiverIDs().get("x509Alias"));
            dataBP = AS2Util.getCryptoHelper().encrypt(dataBP, receiverCert, algorithm, contentTxfrEncoding);
        }

        String t = dataBP.getEncoding();
        if ((t == null || t.length() < 1) && "true".equalsIgnoreCase(partnership.getAttribute(org.openas2.partner.Partnership.PA_SET_CONTENT_TRANSFER_ENCODING_OMBP))) {
            dataBP.setHeader("Content-Transfer-Encoding", contentTxfrEncoding);
        }
        return dataBP;
    }

    protected void calcAndStoreMic(Message msg, MimeBodyPart mbp, boolean includeHeaders) throws Exception {
        String mdnOptions = msg.getPartnership().getAttributeOrProperty(org.openas2.partner.Partnership.PA_AS2_MDN_OPTIONS, null);
        if (mdnOptions == null || mdnOptions.length() < 1) {
            throw new OpenAS2Exception("Partner attribute " + org.openas2.partner.Partnership.PA_AS2_MDN_OPTIONS + "is required but can be set to \"none\"");
        }
        if ("none".equalsIgnoreCase(mdnOptions)) {
            return;
        }
        DispositionOptions dispOptions = new DispositionOptions(mdnOptions);
        msg.setCalculatedMIC(AS2Util.getCryptoHelper().calculateMIC(mbp, dispOptions.getMicalg(), includeHeaders, msg.getPartnership().isPreventCanonicalization()));
        // Generate some alternative MIC's to see if the partner is somehow using a
        // different default
        String tmic = AS2Util.getCryptoHelper().calculateMIC(mbp, dispOptions.getMicalg(), includeHeaders, !msg.getPartnership().isPreventCanonicalization());
        log.info("MIC outbound with forced reversed prevent canocalization: " + tmic + msg.getLogMsgID());
        tmic = AS2Util.getCryptoHelper().calculateMIC(msg.getData(), dispOptions.getMicalg(), false, msg.getPartnership().isPreventCanonicalization());
        log.info("MIC outbound with forced exclude headers flag: " + tmic + msg.getLogMsgID());

    }

    protected void addCustomOuterMimeHeaders(Message msg, MimeBodyPart dataBP) throws MessagingException {
        Map<String, String> hdrs = msg.getCustomOuterMimeHeaders();
        if (hdrs == null) {
            return;
        }
        for (Map.Entry<String, String> entry : hdrs.entrySet()) {
            dataBP.addHeader(entry.getKey(), entry.getValue());
        }
    }

    private void buildMessageData(AS2Message msg, FileDataSource dataSource, String contentType) throws OpenAS2Exception {
        MimeBodyPart body = new MimeBodyPart();
        try {
            body.setDataHandler(new DataHandler(dataSource));
            body.setHeader("Content-Type", contentType);
        } catch (MessagingException e) {
            throw new OpenAS2Exception("Failed to set properties on mime body part: " + e.getMessage(), e);
        }
        setAdditionalMetaData(msg, body);
        msg.setData(body);
    }

    private void setAdditionalMetaData(Message msg, MimeBodyPart mimeBodyPart) throws OpenAS2Exception {
        try {
            // send filename by default
            String contentDisposition = "Attachment; filename=\"" + msg.getAttribute(FileAttribute.MA_FILENAME) + "\"";
            mimeBodyPart.setHeader("Content-Disposition", contentDisposition);
            msg.setContentDisposition(contentDisposition);
            /*
             * Not sure it should be set at this level as there is no encoding of the
             * content at this point so make it configurable
             */
            if (msg.getPartnership().isSetTransferEncodingOnInitialBodyPart()) {
                String contentTxfrEncoding = msg.getPartnership().getAttribute(org.openas2.partner.Partnership.PA_CONTENT_TRANSFER_ENCODING);
                if (contentTxfrEncoding == null) {
                    contentTxfrEncoding = Session.DEFAULT_CONTENT_TRANSFER_ENCODING;
                }
                try {
                    mimeBodyPart.setHeader("Content-Transfer-Encoding", contentTxfrEncoding);
                } catch (MessagingException e) {
                    throw new OpenAS2Exception("Failed to set content transfer encoding in created MimeBodyPart: " + org.openas2.logging.Log.getExceptionMsg(e), e);
                }
            }

        } catch (MessagingException me) {
            throw new WrappedException(me);
        }
    }

    private AS2Message buildAs2Message(String fileName, Map<String, String> headers, Partnership partnership) throws InvalidParameterException {
        String as2From = headers.get("AS2-From");
        String as2To = headers.get("AS2-To");
        if (partnership != null) {
            AS2Message msg = new AS2Message();
            msg.setAttribute(FileAttribute.MA_FILENAME, fileName);
            msg.setPayloadFilename(fileName);
            buildPartnership(as2From, as2To, msg, partnership);
            msg.updateMessageID();
            msg.setHeader("AS2-To", as2To);
            msg.setHeader("AS2-From", as2From);
            return msg;
        } else {
            throw new AS2Exception(StatusCode.AS2_PARTNERSHIP_NOT_EXISTS.args(as2From, as2To));
        }
    }

    private void buildPartnership(String as2From, String as2To, AS2Message msg, Partnership partnership) throws InvalidParameterException {
        msg.setContentType("application/EDI-X12");
        msg.getAttributes().put("as2_url", partnership.getAs2Url());
        msg.getPartnership().setReceiverID(org.openas2.partner.Partnership.PID_AS2, as2To);
        msg.getPartnership().setSenderID(org.openas2.partner.Partnership.PID_AS2, as2From);
        msg.setAttribute(org.openas2.partner.Partnership.PA_SUBJECT, partnership.getSubject());
        /**
         * Subject Name should be formatted, pls
         * @see BasePartnershipFactory#updatePartnership(Message, boolean)
         */
        String subject = msg.getPartnership().getAttribute(org.openas2.partner.Partnership.PA_SUBJECT);
        if (subject != null) {
            msg.setSubject(ParameterParser.parse(subject, new MessageParameters(msg)));
        }
        msg.getPartnership().setSenderID(org.openas2.partner.Partnership.PID_EMAIL, partnership.getMyAs2Email());
        msg.getPartnership().setAttribute(org.openas2.partner.Partnership.PA_ENCRYPTION_ALGORITHM, partnership.getEncrypt());
        msg.getPartnership().setAttribute(org.openas2.partner.Partnership.PA_SIGNATURE_ALGORITHM, partnership.getSign());
        // mdn options
        msg.getPartnership().setAttribute(org.openas2.partner.Partnership.PA_AS2_MDN_OPTIONS, partnership.getAs2MdnOptions());
        // compression_type, only two type can be set-binary/base64
        msg.getPartnership().setAttribute(org.openas2.partner.Partnership.PA_COMPRESSION_TYPE, partnership.getCompression());
        msg.getPartnership().setAttribute(org.openas2.partner.Partnership.PA_REMOVE_PROTECTION_ATTRIB, partnership.getRemoveCmsAlgorithmProtectionAttrib());
        msg.getPartnership().setAttribute(org.openas2.partner.Partnership.PA_AS2_MDN_TO, partnership.getAs2MdnTo());
        msg.getPartnership().setAttribute(org.openas2.partner.Partnership.PA_AS2_RECEIPT_OPTION, partnership.getAs2ReceiptOption());
        msg.getPartnership().setAttribute(org.openas2.partner.Partnership.PA_AS2_URL, partnership.getAs2Url());
    }

    private void sendMessage(String url, AS2Message msg, MimeBodyPart securedData, Cert cert, TrackLog trackLog, Partnership partnership
    ) throws Exception {
        URL urlObj = new URL(url);
        InternetHeaders ih = getHttpHeaders(msg, securedData);
        Enumeration<Header> headers = ih.getAllHeaders();
        msg.setAttribute(NetAttribute.MA_DESTINATION_IP, urlObj.getHost());
        Map<String, String> httpOptions = getHttpOptions();
        httpOptions.put(HTTPUtil.PARAM_HTTP_USER, msg.getPartnership().getAttribute(HTTPUtil.PARAM_HTTP_USER));
        httpOptions.put(HTTPUtil.PARAM_HTTP_PWD, msg.getPartnership().getAttribute(HTTPUtil.PARAM_HTTP_PWD));
        long maxSize = msg.getPartnership().getNoChunkedMaxSize();
        ResponseWrapper resp = HTTPUtil.execRequest(HTTPUtil.Method.POST, url, headers, null, securedData.getInputStream(), httpOptions, maxSize);
        // Check the HTTP Response code
        int rc = resp.getStatusCode();
        if ((rc != HttpURLConnection.HTTP_OK) && (rc != HttpURLConnection.HTTP_CREATED) && (rc != HttpURLConnection.HTTP_ACCEPTED) && (rc != HttpURLConnection.HTTP_PARTIAL) && (rc != HttpURLConnection.HTTP_NO_CONTENT)) {
            msg.setLogMsg("Error sending message. URL: " + url + " ::: Response Code: " + rc + " " + resp.getStatusPhrase() + " ::: Response Message: " + resp.getBody().toString());
            trackLog.setStatus(AS2StatusEnum.SEND_EDI_FAIL.getValue());
            trackLog.setErrorMessage(msg.getLogMsg());
            throw new HttpResponseException(url, rc, resp.getStatusPhrase());
        }
        trackLog.setStatus(AS2StatusEnum.SEND_EDI_SUCCESSFULLY.getValue());
        // Process the mdn returned by receiver
        processResponse(msg, resp, cert, partnership, trackLog);
    }

    private void processResponse(AS2Message msg, ResponseWrapper response, Cert cert, Partnership partnership, TrackLog trackLog) throws UnsupportedEncodingException {
        // Process the mdn return by receiver
        if (!msg.isConfiguredForMDN()) {
            return;
        }
        // Check if it will be a Sync or AsyncMDN

        // Create a MessageMDN and copy HTTP headers
        MessageMDN mdn = new AS2MessageMDN((AS2Message) msg, false);

        mdn.copyHeaders(response.getHeaders());
        // process encoding problems for chinese
        mdn.setHeader("Date", new String(response.getHeaders().getHeader("Date")[0].getBytes("iso8859-1"), "utf-8"));
        mdn.getPartnership().setSenderID(org.openas2.partner.Partnership.PID_AS2, StringUtil.removeDoubleQuotes(mdn.getHeader("AS2-From")));
        mdn.getPartnership().setReceiverID(org.openas2.partner.Partnership.PID_AS2, StringUtil.removeDoubleQuotes(mdn.getHeader("AS2-To")));

        updatePartnership(mdn, partnership);

        msg.setStatus(Message.MSG_STATUS_MDN_PROCESS_INIT);
        try {
            /**
             * @see AS2Util#processMDN(AS2Message, byte[], OutputStream, boolean, Session, Object)
             * TODO parse the mdn returned by receiver
             */
            // Log significant msg state
            MimeBodyPart part;
            try {
                part = new MimeBodyPart(mdn.getHeaders(), response.getBody());
                msg.getMDN().setData(part);
            } catch (MessagingException e1) {
                throw new OpenAS2Exception("Error receiving MDN. Processing stopped.");
            }
            String x509_alias = (String) msg.getPartnership().getReceiverIDs().get("x509Alias");
            X509Certificate senderCert = cert.getX509Certificate(x509_alias);

            AS2Util.parseMDN(msg, senderCert);
            AS2Util.checkMDN(msg);
            trackLog.setStatus(AS2StatusEnum.DECRYPT_MDN_SUCCESSFULLY.getValue());

            String objectName = getFileName(partnership, ".mdn");

            String key = "private/" +
                    partnership.getTenantId() +
                    "/" +
                    partnership.getMyAs2Id() +
                    "/" +
                    partnership.getPartnerAs2Id() +
                    "/" +
                    "mdn" +
                    "/" +
                    objectName;

            awsS3Component.putObject(awsS3Component.getOutBucket(), key,
                    mdn.getData().getInputStream(), "text/plain");
            trackLog.setMdnUrl(key);
            trackLog.setStatus(AS2StatusEnum.SAVE_DECRYPT_MDN_2_S3_SUCCESSFULLY.getValue());

            msg.setOption("STATE", Message.MSG_STATE_MSG_SENT_MDN_RECEIVED_OK);
        } catch (Exception e) {
            if (Message.MSG_STATUS_MDN_PROCESS_INIT.equals(msg.getStatus()) || Message.MSG_STATUS_MDN_PARSE.equals(msg.getStatus()) || !(e instanceof OpenAS2Exception)) {
                /*
                 * Cannot identify the target if in init or parse state so not sure what the
                 * best course of action is apart from do nothing
                 */
                msg.setLogMsg("Unhandled error condition processing synchronous MDN. Message and associated files cleanup will be attempted but may be in an unknown state.");
            } else {
                /*
                 * Most likely a resend abort of max resend reached if OpenAS2Exception so do
                 * not log as should have been logged upstream ... just clean up the mess
                 */
                // Must have received MDN successfully
                msg.setLogMsg("Exception receiving synchronous MDN. Message and associated files cleanup will be attempted but may be in an unknown state.");
            }
        }
    }

    private void updatePartnership(MessageMDN mdn, Partnership partnership) {
        mdn.getPartnership().getReceiverIDs().putAll(partnership.generateMap(true));
        mdn.getPartnership().getSenderIDs().putAll(partnership.generateMap(false));
    }

    protected InternetHeaders getHttpHeaders(Message msg, MimeBodyPart securedData) throws MessagingException {
        org.openas2.partner.Partnership partnership = msg.getPartnership();
        InternetHeaders ih = new InternetHeaders();

        ih.addHeader(HTTPUtil.HEADER_CONNECTION, "close, TE");
        String userAgent = Properties.getProperty(Properties.HTTP_USER_AGENT_PROP, msg.getAppTitle() + " (" + AS2SenderModule.class.getSimpleName() + ")");
        ih.addHeader("User-Agent", userAgent);

        // Ensure date is formatted in english so there are only USASCII chars to avoid
        // error
        ih.addHeader("Date", DateUtil.formatDate(Properties.getProperty("HTTP_HEADER_DATE_FORMAT", "EEE, dd MMM yyyy HH:mm:ss Z"), Locale.ENGLISH));
        ih.addHeader("Message-ID", msg.getMessageID());
        ih.addHeader("Mime-Version", "1.0"); // make sure this is the
        // encoding used in the msg, run TBF1
        try {
            ih.addHeader("Content-Type", securedData.getContentType());
        } catch (MessagingException e) {
            ih.addHeader("Content-Type", msg.getContentType());
        }
        // AS2 V1.2 additionally supports EDIINT-Features
        // ih.addHeader("EDIINT-Features","CEM,multiple-attachments");
        // TODO (possibly implement???)
        ih.addHeader("AS2-Version", "1.1"); // RFC6017 - AS2 V1.1 supports compression
        /*
         * The Content-Transfer-Encoding header is now a restricted header for HTTP so
         * allow it to be controlled by config at partnership level Java will
         * automatically remove this even if set unless the
         * sun.net.http.allowRestrictedHeaders property is set to "true"
         */
        if ("true".equalsIgnoreCase(System.getProperty("sun.net.http.allowRestrictedHeaders", "false"))) {
            String cte = null;
            cte = msg.getPartnership().getAttributeOrProperty(org.openas2.partner.Partnership.PA_CONTENT_TRANSFER_ENCODING, null);
            if (cte != null) {
                if ("true".equalsIgnoreCase(msg.getPartnership().getAttributeOrProperty(org.openas2.partner.Partnership.PA_SET_CONTENT_TRANSFER_ENCODING_HTTP, "false"))) {
                    ih.addHeader("Content-Transfer-Encoding", cte);
                }
            }
        }
        ih.addHeader("Recipient-Address", partnership.getAttribute(org.openas2.partner.Partnership.PA_AS2_URL));
        String rId = partnership.getReceiverID(org.openas2.partner.Partnership.PID_AS2);
        if (rId.contains(" ")) {
            rId = "\"" + rId + "\"";
        }
        ih.addHeader("AS2-To", rId);
        String sId = partnership.getSenderID(org.openas2.partner.Partnership.PID_AS2);
        if (sId.contains(" ")) {
            sId = "\"" + sId + "\"";
        }
        ih.addHeader("AS2-From", sId);
        ih.addHeader("Subject", msg.getSubject());
        ih.addHeader("From", partnership.getSenderID(org.openas2.partner.Partnership.PID_EMAIL));
        String dispTo = partnership.getAttribute(org.openas2.partner.Partnership.PA_AS2_MDN_TO);
        if (dispTo != null) {
            ih.addHeader("Disposition-Notification-To", dispTo);
        }
        String dispOptions = partnership.getAttribute(org.openas2.partner.Partnership.PA_AS2_MDN_OPTIONS);
        if (dispOptions != null && !"none".equalsIgnoreCase(dispOptions)) {
            ih.addHeader("Disposition-Notification-Options", dispOptions);
        }
        String receiptOption = partnership.getAttribute(org.openas2.partner.Partnership.PA_AS2_RECEIPT_OPTION);
        if (StringUtils.isNotEmpty(receiptOption)) {
            ih.addHeader("Receipt-Delivery-Option", receiptOption);
        }
        String contentDisp;
        try {
            contentDisp = securedData.getDisposition();
        } catch (MessagingException e) {
            contentDisp = msg.getContentDisposition();
        }
        if (contentDisp != null) {
            ih.addHeader("Content-Disposition", contentDisp);
        }
        if ("true".equalsIgnoreCase((partnership.getAttribute(org.openas2.partner.Partnership.PA_ADD_CUSTOM_MIME_HEADERS_TO_HTTP)))) {
            for (Map.Entry<String, String> entry : msg.getCustomOuterMimeHeaders().entrySet()) {
                ih.addHeader(entry.getKey(), entry.getValue());
            }
        }
        return ih;
    }

    public Map<String, String> getHttpOptions() throws OpenAS2Exception {
        Map<String, String> options = new HashMap<String, String>();
        options.put(HTTPUtil.PARAM_READ_TIMEOUT, "60000");
        options.put(HTTPUtil.PARAM_CONNECT_TIMEOUT, "60000");
        options.put(HTTPUtil.PARAM_SOCKET_TIMEOUT, "60000");
        return options;
    }

    private static Map<String, String> generateCorsMap() {
        Map<String, String> headers = new HashMap<>();
        headers.put("Access-Control-Allow-Origin", "*");
        headers.put("Access-Control-Allow-Headers", "Origin, X-Requested-With, Content-Type, Accept, Authorization, appId, Appid, appid, AS2-From, AS2-To, AS2-Version, Message-ID, Date, Content-Transfer-Encoding, Content-Disposition, Disposition-Notification-To, Disposition-Notification-Options");
        headers.put("Access-Control-Allow-Methods", "GET, POST, PUT, OPTIONS");
        headers.put("Access-Control-Allow-Credentials", "true");
        return headers;
    }
}
