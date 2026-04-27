package com.windingflow.lambda.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.windingflow.lambda.common.enums.AS2StatusEnum;
import com.windingflow.lambda.common.exception.AS2Exception;
import com.windingflow.lambda.common.model.StatusCode;
import com.windingflow.lambda.component.AwsS3Component;
import com.windingflow.lambda.component.SQSComponent;
import com.windingflow.lambda.pojo.Cert;
import com.windingflow.lambda.pojo.Partnership;
import com.windingflow.lambda.pojo.TrackLog;
import com.windingflow.lambda.pojo.serializer.AttributeValueJsonSerializer;
import com.windingflow.lambda.service.impl.CertServiceImpl;
import com.windingflow.lambda.service.impl.PartnershipServiceImpl;
import com.windingflow.lambda.service.impl.TrackLogServiceImpl;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.openas2.OpenAS2Exception;
import org.openas2.Session;
import org.openas2.WrappedException;
import org.openas2.lib.helper.ICryptoHelper;
import org.openas2.message.*;
import org.openas2.params.InvalidParameterException;
import org.openas2.params.MessageParameters;
import org.openas2.params.ParameterParser;
import org.openas2.partner.BasePartnershipFactory;
import org.openas2.processor.sender.AS2SenderModule;
import org.openas2.processor.sender.HttpResponseException;
import org.openas2.util.Properties;
import org.openas2.util.*;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import javax.activation.DataHandler;
import javax.activation.FileDataSource;
import javax.mail.Header;
import javax.mail.MessagingException;
import javax.mail.internet.InternetHeaders;
import javax.mail.internet.MimeBodyPart;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;
import java.util.*;

/**
 * @author: admin
 * @date: 2023/9/22 16:54
 * @description:
 */

@Slf4j
public abstract class AbstractSendLambda extends AbstractLogLambda {

    @Inject
    AwsS3Component awsS3Component;

    @Inject
    TrackLogServiceImpl trackLogService;

    @Inject
    PartnershipServiceImpl partnershipService;

    @Inject
    CertServiceImpl certService;

    @Inject
    SQSComponent sqsComponent;

    @ConfigProperty(name = "lambda.logger.level")
    String logLevel;

    Gson gson = new GsonBuilder().setPrettyPrinting().create();

    ObjectMapper objectMapper = new ObjectMapper();

    public AbstractSendLambda() {
        SimpleModule module = new SimpleModule();
        module.addSerializer(AttributeValue.class, new AttributeValueJsonSerializer());
        objectMapper.registerModule(module);
    }

    protected AS2Message buildAs2Message(String fileName, String myAs2Id, String partnerAs2Id, Partnership partnership) throws InvalidParameterException {
        if (partnership != null) {
            AS2Message msg = new AS2Message();
            msg.setAttribute(FileAttribute.MA_FILENAME, fileName);
            msg.setPayloadFilename(fileName);
            buildPartnership(myAs2Id, partnerAs2Id, msg, partnership);
            msg.updateMessageID();
            msg.setHeader("AS2-To", partnerAs2Id);
            msg.setHeader("AS2-From", myAs2Id);
            return msg;
        } else {
            throw new AS2Exception(StatusCode.AS2_PARTNERSHIP_NOT_EXISTS.args(myAs2Id, partnerAs2Id));
        }
    }

    protected void buildPartnership(String as2From, String as2To, AS2Message msg, Partnership partnership) throws InvalidParameterException {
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

    protected void buildMessageData(AS2Message msg, FileDataSource dataSource, String contentType) throws OpenAS2Exception {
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

    protected void setAdditionalMetaData(Message msg, MimeBodyPart mimeBodyPart) throws OpenAS2Exception {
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

    protected void updatePartnership(Partnership partnership, AS2Message msg) {
        msg.getPartnership().getReceiverIDs().putAll(partnership.generateMap(false));
        msg.getPartnership().getSenderIDs().putAll(partnership.generateMap(true));
    }

    protected MimeBodyPart encryptData(AS2Message msg, Cert cert) throws OpenAS2Exception {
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

    protected MimeBodyPart secure(AS2Message msg, Cert cert) throws Exception {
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

    protected void sendMessage(String url, AS2Message msg, MimeBodyPart securedData, Cert cert, TrackLog trackLog, Partnership partnership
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
            msg.setLogMsg("Error sending message. URL: " + url + " ::: Response Code: " + rc + " " + resp.getStatusPhrase() + " ::: Response Message: " + Arrays.toString(resp.getBody()));
            log.info("Error sending message. URL: {} ::: Response Code: {} {} ::: Response Message: {}", url, rc, resp.getStatusPhrase(), Arrays.toString(resp.getBody()));
            trackLog.setStatus(AS2StatusEnum.SEND_EDI_FAIL.getValue());
            trackLog.setErrorMessage(Arrays.toString(resp.getBody()));
            throw new HttpResponseException(url, rc, resp.getStatusPhrase());
        }
        trackLog.setStatus(AS2StatusEnum.SEND_EDI_SUCCESSFULLY.getValue());
        // Process the mdn returned by receiver
        processResponse(msg, resp, cert, partnership, trackLog);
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

    protected void processResponse(AS2Message msg, ResponseWrapper response, Cert cert, Partnership partnership, TrackLog trackLog) throws UnsupportedEncodingException {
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
             * @see AS2Util#processMDN(AS2Message, byte[], java.io.OutputStream, boolean, Session, Object)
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

            String key = "private/" +
                    partnership.getTenantId() +
                    "/" +
                    partnership.getPartnerAs2Id() +
                    "/" +
                    partnership.getMyAs2Id() +
                    "/" +
                    "mdn" +
                    "/" +
                    getFileName(partnership, ".mdn");

            awsS3Component.putObject(awsS3Component.getOutBucket(), key, mdn.getData().getInputStream(), "text/plain");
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

    protected void updatePartnership(MessageMDN mdn, Partnership partnership) {
        mdn.getPartnership().getReceiverIDs().putAll(partnership.generateMap(true));
        mdn.getPartnership().getSenderIDs().putAll(partnership.generateMap(false));
    }

    public Map<String, String> getHttpOptions() throws OpenAS2Exception {
        Map<String, String> options = new HashMap<String, String>();
        options.put(HTTPUtil.PARAM_READ_TIMEOUT, "10000");
        options.put(HTTPUtil.PARAM_CONNECT_TIMEOUT, "10000");
        options.put(HTTPUtil.PARAM_SOCKET_TIMEOUT, "10000");
        return options;
    }

    protected String getFileName(Partnership partnership, String suffix) {
        return partnership.getMyAs2Id() + "-" + System.currentTimeMillis() + "-" + partnership.getPartnerAs2Id() + suffix;
    }

}