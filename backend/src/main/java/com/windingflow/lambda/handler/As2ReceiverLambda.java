package com.windingflow.lambda.handler;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestStreamHandler;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.internal.LinkedTreeMap;
import com.windingflow.lambda.common.enums.AS2StatusEnum;
import com.windingflow.lambda.common.exception.AS2Exception;
import com.windingflow.lambda.common.model.Assert;
import com.windingflow.lambda.common.model.BaseResponse;
import com.windingflow.lambda.common.model.StatusCode;
import com.windingflow.lambda.component.AwsS3Component;
import com.windingflow.lambda.pojo.Cert;
import com.windingflow.lambda.pojo.Partnership;
import com.windingflow.lambda.pojo.TrackLog;
import com.windingflow.lambda.service.impl.CertServiceImpl;
import com.windingflow.lambda.service.impl.PartnershipServiceImpl;
import com.windingflow.lambda.service.impl.TrackLogServiceImpl;
import com.windingflow.lambda.util.LambdaHttpUtil;
import com.windingflow.lambda.util.NetUtils;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.bouncycastle.cms.jcajce.ZlibExpanderProvider;
import org.bouncycastle.mail.smime.SMIMECompressed;
import org.bouncycastle.mail.smime.SMIMEUtil;
import org.eclipse.microprofile.config.ConfigProvider;
import org.openas2.OpenAS2Exception;
import org.openas2.Session;
import org.openas2.WrappedException;
import org.openas2.cert.CertificateNotFoundException;
import org.openas2.cert.KeyNotFoundException;
import org.openas2.lib.helper.ICryptoHelper;
import org.openas2.lib.message.AS2Standards;
import org.openas2.message.AS2Message;
import org.openas2.message.AS2MessageMDN;
import org.openas2.message.MessageMDN;
import org.openas2.message.NetAttribute;
import org.openas2.params.MessageParameters;
import org.openas2.params.ParameterParser;
import org.openas2.processor.receiver.AS2ReceiverModule;
import org.openas2.util.Properties;
import org.openas2.util.*;

import javax.activation.DataHandler;
import javax.mail.MessagingException;
import javax.mail.internet.*;
import java.io.*;
import java.net.HttpURLConnection;
import java.nio.charset.StandardCharsets;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;
import java.util.*;

/**
 * @author xiaojunfeng
 * @description
 * @date 2022/12/31
 */
@Named("As2ReceiverLambda")
public class As2ReceiverLambda extends AbstractLogLambda implements RequestStreamHandler {

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    @Inject
    PartnershipServiceImpl partnershipService;

    @Inject
    CertServiceImpl certService;

    @Inject
    AwsS3Component awsS3Component;

    @Inject
    TrackLogServiceImpl as2TrackLogService;


    public String getValueIgnoreCase(LinkedTreeMap<String, String> headers, String key) {
        String value = headers.get(key);
        return StringUtils.isNotEmpty(value) ? value : (headers.containsKey(key.toLowerCase()) ? headers.get(key.toLowerCase()) : headers.get(key.toUpperCase()));
    }
    @Override
    public void handleRequest(InputStream input, OutputStream output, Context context) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.ISO_8859_1));
        HashMap event = gson.fromJson(reader, HashMap.class);
        LinkedTreeMap headers = (LinkedTreeMap) event.get("headers");
        PrintWriter writer = new PrintWriter(new BufferedWriter(new OutputStreamWriter(output, StandardCharsets.UTF_8)));
        TrackLog trackLog = new TrackLog();
        UUID uuid = UUID.randomUUID();
        trackLog.setId(uuid.toString());
        logger.info("headers={}", gson.toJson(headers));
        try {
            MimeBodyPart receivedPart = getMimeBodyPart(event, headers);

            ICryptoHelper ch = AS2Util.getCryptoHelper();
            Partnership partnership = partnershipService.getPartnershipByAs2Id(getValueIgnoreCase(headers, "AS2-To"), getValueIgnoreCase(headers, "AS2-From"));
            Assert.isTrue(partnership != null, StatusCode.AS2_PARTNERSHIP_NOT_EXISTS.args(getValueIgnoreCase(headers, "AS2-To")));

            // fullfill tracklog data
            trackLog.setType(TrackLog.TYPE_RECEIVE);
            trackLog.setPartnerAs2Id(partnership.getPartnerAs2Id());
            trackLog.setAppId(partnership.getAppId());
            trackLog.setMyAs2Id(partnership.getMyAs2Id());
            trackLog.setPartnerAs2Alias(partnership.getPartnerAs2Alias());
            trackLog.setMyAs2Alias(partnership.getMyAs2Alias());
            trackLog.setTenantId(partnership.getTenantId());
            trackLog.setStatus(AS2StatusEnum.WAIT_TO_DECRYPT_EDI.getValue());

            String receiver = partnership.getMyAs2Alias();
            String sender = partnership.getPartnerAs2Alias();

            Cert cert = certService.getCertByAs2Id(getValueIgnoreCase(headers, "AS2-To"), getValueIgnoreCase(headers, "AS2-From"));
            Assert.isTrue(cert != null, StatusCode.AS2_CERT_NOT_EXISTS.args(getValueIgnoreCase(headers, "AS2-To")));

            if (ch.isEncrypted(receivedPart)) {
                X509Certificate receiverCert = cert.getX509Certificate(receiver);
                PrivateKey receiverKey = cert.getPrivateKey(receiver);
                receivedPart = AS2Util.getCryptoHelper().decrypt(receivedPart, receiverCert, receiverKey);
            }
            if (ch.isCompressed(receivedPart)) {
                SMIMECompressed compressed = new SMIMECompressed(receivedPart);
                // decompression step MimeBodyPart
                receivedPart = SMIMEUtil.toMimeBodyPart(compressed.getContent(new ZlibExpanderProvider()));
            }
            String mic = null;
            if (ch.isSigned(receivedPart)) {
                X509Certificate senderCert = cert.getX509Certificate(sender);
                receivedPart = AS2Util.getCryptoHelper().verifySignature(receivedPart, senderCert);
                mic = ch.calculateMIC(receivedPart, new DispositionOptions(getValueIgnoreCase(headers, "Disposition-Notification-Options")).getMicalg(), true, false);
            }
            if (ch.isCompressed(receivedPart)) {
                SMIMECompressed compressed = new SMIMECompressed(receivedPart);
                // decompression step MimeBodyPart
                receivedPart = SMIMEUtil.toMimeBodyPart(compressed.getContent(new ZlibExpanderProvider()));
            }

            logger.info("------------------------------decrypt ok------------------------------");
            logger.info(new String(IOUtils.toByteArray(receivedPart.getInputStream())));
            logger.info("------------------------------decrypt end------------------------------");

            trackLog.setStatus(AS2StatusEnum.DECRYPT_EDI_SUCCESSFULLY.getValue());
            // generate AS2Message here
            AS2Message msg = createMessage(headers);
            msg.setData(receivedPart);
            // save edi to S3
            String fileName = getFileName(uuid, ".edi");
            String key = "private/" +
                    partnership.getTenantId() +
                    "/" +
                    partnership.getPartnerAs2Id() +
                    "/" +
                    partnership.getMyAs2Id() +
                    "/" +
                    "inbox" +
                    "/" +
                    fileName;
            awsS3Component.putObject(awsS3Component.getInBucket(), key,
                    msg.getData().getInputStream(), "text/plain");

            trackLog.setBucketName(awsS3Component.getInBucket());
            trackLog.setEdiUrl(key);
            trackLog.setStatus(AS2StatusEnum.SAVE_DECRYPT_EDI_2_S3_SUCCESSFULLY.getValue());

            // Check if request is forwarded by a reverse proxy
            String sourceIpAddress = msg.getXForwardedFor();
            if (sourceIpAddress == null) {
                sourceIpAddress = msg.getXRealIP();
            }
            if (sourceIpAddress != null) {
                msg.setAttribute(NetAttribute.MA_SOURCE_IP, sourceIpAddress);
            }
            msg.getPartnership().setSenderID(org.openas2.partner.Partnership.PID_AS2, msg.getHeader("As2-From"));
            msg.getPartnership().setReceiverID(org.openas2.partner.Partnership.PID_AS2, msg.getHeader("As2-To"));
            // update partnership for msg
            updatePartnership(partnership, msg);

            MessageMDN mdn = createMdn(msg, new DispositionType("automatic-action", "MDN-sent-automatically",
                    "processed"), mic, AS2ReceiverModule.DISP_SUCCESS, cert);

            // save mdn to s3
            fileName = getFileName(uuid, ".mdn");
            key = "private/" +
                    partnership.getTenantId() +
                    "/" +
                    partnership.getPartnerAs2Id() +
                    "/" +
                    partnership.getMyAs2Id() +
                    "/" +
                    "mdn" +
                    "/" +
                    fileName;
            awsS3Component.putObject(awsS3Component.getInBucket(), key,
                    msg.getData().getInputStream(), "text/plain");

            trackLog.setMdnUrl(key);
            trackLog.setStatus(AS2StatusEnum.CREATE_MDN_2_S3_SUCCESSFULLY.getValue());

            if (isRequestingMDN(headers)) {
                logger.info("------------------------------begin to send mdn------------------------------");
                ByteArrayOutputStream dataStream = new ByteArrayOutputStream();
                MimeBodyPart part = mdn.getData();
                try {
                    part.writeTo(dataStream);
                } catch (Exception e) {
                    WrappedException we = new WrappedException("Error writing MDN to byte array.", e);
                    we.addSource(OpenAS2Exception.SOURCE_MESSAGE, msg);
                    throw new WrappedException(we);
                }
                LambdaHttpUtil.send(output, HttpURLConnection.HTTP_OK, dataStream, mdn.getHeaders().getAllHeaders());
                logger.info("------------------------------end to send mdn------------------------------");
            }
            trackLog.setStatus(AS2StatusEnum.SEND_MDN_SUCCESSFULLY.getValue());
        } catch (AS2Exception as2Exception) {
            logger.error(as2Exception.getMessage());
            trackLog.setStatus(AS2StatusEnum.AS2_EXCEPTION.getValue());
            trackLog.setErrorMessage(as2Exception.getMessage());
            writer.write(gson.toJson(BaseResponse.buildResponse(as2Exception.getCode())));
        } catch (Exception e) {
            logger.error("Error:", e);
            trackLog.setStatus(AS2StatusEnum.ERROR.getValue());
            trackLog.setErrorMessage(e.getMessage());
            // 判断是否有myAs2Id和partnerAs2Id
            if (StringUtils.isBlank(trackLog.getMyAs2Id()) || StringUtils.isBlank(trackLog.getPartnerAs2Id())) {
                // 从Header获取对应的as2Id写入
                trackLog.setPartnerAs2Id(headers.get("As2-From").toString());
                trackLog.setMyAs2Id(headers.get("As2-To").toString());
                trackLog.setHeaders(gson.toJson(headers));
                trackLog.setBody((String) event.get("body"));
            }
            BaseResponse result = BaseResponse.buildResponse(StatusCode.UNKNOWN_EXCEPTION);
            logger.info("Process failed, response is {}", result);
            writer.write(gson.toJson(result));
        } finally {
            reader.close();
            writer.close();
            // 保存记录
            logger.info("----------------track log {}----------------", trackLog);
            trackLog.setGmtModified(new Date());
            trackLog.setGmtCreate(new Date());
            as2TrackLogService.save(trackLog);
        }
    }


    private String getFileName(UUID uuid, String suffix) {
        return uuid.toString() + suffix;
    }

    private MimeBodyPart getMimeBodyPart(HashMap event, LinkedTreeMap headers) throws MessagingException {
        byte[] byteBody = Base64.getDecoder().decode((String) event.get("body"));
        ContentType receivedContentType = new ContentType(getValueIgnoreCase(headers, "Content-Type"));
        MimeBodyPart receivedPart = new MimeBodyPart();
        receivedPart.setDataHandler(new DataHandler(new ByteArrayDataSource(byteBody, receivedContentType.toString(), null)));
        receivedPart.setHeader("content-type", receivedContentType.toString());
        String cte = receivedPart.getEncoding();
        if (StringUtils.isBlank(cte)) {
            // Not in the MimeBodyPart so try the HTTP headers...
            cte = getValueIgnoreCase(headers, "Content-Transfer-Encoding");
            // Nada ... set to system default
            if (StringUtils.isBlank(cte)) {
                cte = Session.DEFAULT_CONTENT_TRANSFER_ENCODING;
            }
            receivedPart.setHeader("Content-Transfer-Encoding", cte);
        }
        receivedPart.setHeader("Content-Disposition", getValueIgnoreCase(headers, "Content-Disposition"));
        receivedPart.setHeader("Content-Description", getValueIgnoreCase(headers, "Content-Description"));
        return receivedPart;
    }


    public static AS2Message createMessage(LinkedTreeMap headers) {
        AS2Message msg = new AS2Message();
        msg.setAttribute(NetAttribute.MA_SOURCE_IP, (String) headers.get("X-Forwarded-For"));
        msg.setAttribute(NetAttribute.MA_SOURCE_PORT, (String) headers.get("X-Forwarded-Port"));
        msg.setAttribute(NetAttribute.MA_DESTINATION_IP, NetUtils.getLocalHost("eth0"));
        msg.setAttribute(NetAttribute.MA_DESTINATION_PORT, ConfigProvider.getConfig().getValue("quarkus.http.port", String.class));
        headers.forEach((k, v) -> {
            msg.setHeader((String) k, (String) v);
        });
        return msg;
    }

    private void updatePartnership(Partnership partnership, AS2Message msg) {
        msg.getPartnership().getReceiverIDs().putAll(partnership.generateMap(true));
        msg.getPartnership().getSenderIDs().putAll(partnership.generateMap(false));
    }

    private MessageMDN createMdn(AS2Message msg, DispositionType disposition, String mic, String text, Cert cert) throws Exception {
        AS2MessageMDN mdn = new AS2MessageMDN(msg, false);
        mdn.setHeader("AS2-Version", "1.1");
        // RFC2822 format: Wed, 04 Mar 2009 10:59:17 +0100
        mdn.setHeader("Date", DateUtil.formatDate("EEE, dd MMM yyyy HH:mm:ss Z"));
        mdn.setHeader(HTTPUtil.HEADER_CONNECTION, "close, TE");
        String userAgent = Properties.getProperty(Properties.HTTP_USER_AGENT_PROP, msg.getAppTitle());
        mdn.setHeader(HTTPUtil.HEADER_USER_AGENT, userAgent);
        mdn.setHeader("Server", userAgent);
        mdn.setHeader("Mime-Version", "1.0");
        mdn.getPartnership().setSenderID(org.openas2.partner.Partnership.PID_AS2, mdn.getHeader("As2-From"));
        mdn.getPartnership().setReceiverID(org.openas2.partner.Partnership.PID_AS2, mdn.getHeader("As2-To"));
        // update partnership for mdn
        updateMdnPartnership(mdn, msg);
        mdn.setHeader("From", msg.getPartnership().getReceiverID(org.openas2.partner.Partnership.PID_EMAIL));
        String subject = mdn.getPartnership().getAttribute(org.openas2.partner.Partnership.PA_SUBJECT);
        if (subject != null) {
            mdn.setHeader("Subject", ParameterParser.parse(subject, new MessageParameters(msg)));
        } else {
            mdn.setHeader("Subject", "Your Requested MDN Response re: " + mdn.getMessage().getSubject());
        }
        mdn.setText(ParameterParser.parse(text, new MessageParameters(msg)));
        mdn.setAttribute(AS2MessageMDN.MDNA_REPORTING_UA, userAgent + "@" + msg.getAttribute(NetAttribute.MA_DESTINATION_IP) + ":" + msg.getAttribute(NetAttribute.MA_DESTINATION_PORT));
        mdn.setAttribute(AS2MessageMDN.MDNA_ORIG_RECIPIENT, "rfc822; " + msg.getHeader("As2-To"));
        mdn.setAttribute(AS2MessageMDN.MDNA_FINAL_RECIPIENT, "rfc822; " + msg.getPartnership().getReceiverID(org.openas2.partner.Partnership.PID_AS2));
        mdn.setAttribute(AS2MessageMDN.MDNA_ORIG_MESSAGEID, msg.getHeader("Message-ID"));
        mdn.setAttribute(AS2MessageMDN.MDNA_DISPOSITION, disposition.toString());

        // Create MessageMDN and set it to AS2Message
        DispositionOptions dispOptions = new DispositionOptions(msg.getHeader("Disposition-Notification-Options"));
        mdn.setAttribute(AS2MessageMDN.MDNA_MIC, mic);
        createMdnData(mdn, dispOptions.getMicalg(), dispOptions.getProtocol(), cert);
        mdn.updateMessageID();

        msg.setMDN(mdn);
        return mdn;
    }


    private static void updateMdnPartnership(AS2MessageMDN mdn, AS2Message msg) {
        // reverse the partnership from as2 msg
        org.openas2.partner.Partnership partnership = msg.getPartnership();
        mdn.getPartnership().copy(partnership);
        mdn.getPartnership().getSenderIDs().putAll(msg.getPartnership().getReceiverIDs());
        mdn.getPartnership().getReceiverIDs().putAll(msg.getPartnership().getSenderIDs());
    }

    public void createMdnData(MessageMDN mdn, String micAlg, String signatureProtocol, Cert cert) throws Exception {
        // Create the text part
        MimeBodyPart textPart = new MimeBodyPart();
        String text = mdn.getText() + "\r\n";
        textPart.setContent(text, "text/plain");
        textPart.setHeader("Content-Type", "text/plain");
        boolean unfoldHeaders = "true".equalsIgnoreCase(mdn.getPartnership().getAttributeOrProperty("remove_http_header_folding", "true"));

        // Create the report part
        MimeBodyPart reportMetaPart = new MimeBodyPart();
        InternetHeaders reportValues = new InternetHeaders();
        reportValues.setHeader("Reporting-UA", mdn.getAttribute(AS2MessageMDN.MDNA_REPORTING_UA));
        reportValues.setHeader("Original-Recipient", mdn.getAttribute(AS2MessageMDN.MDNA_ORIG_RECIPIENT));
        reportValues.setHeader("Final-Recipient", mdn.getAttribute(AS2MessageMDN.MDNA_FINAL_RECIPIENT));
        reportValues.setHeader("Original-Message-ID", mdn.getAttribute(AS2MessageMDN.MDNA_ORIG_MESSAGEID));
        reportValues.setHeader("Disposition", mdn.getAttribute(AS2MessageMDN.MDNA_DISPOSITION));
        reportValues.setHeader("Received-Content-MIC", mdn.getAttribute(AS2MessageMDN.MDNA_MIC));
        Enumeration<String> reportEn = reportValues.getAllHeaderLines();
        StringBuffer reportData = new StringBuffer();
        while (reportEn.hasMoreElements()) {
            reportData.append(reportEn.nextElement()).append("\r\n");
        }
        reportData.append("\r\n");
        String reportText = reportData.toString();
        reportMetaPart.setContent(reportText, AS2Standards.DISPOSITION_TYPE);
        reportMetaPart.setHeader("Content-Type", AS2Standards.DISPOSITION_TYPE);

        // Create the multipart to hold the report parts
        MimeMultipart reportMultiPart = new MimeMultipart(AS2Standards.REPORT_SUBTYPE, textPart, reportMetaPart);
        MimeBodyPart reportPart = new MimeBodyPart();
        reportPart.setContent(reportMultiPart);
        //IMPORTANT: Set the Content-Type AFTER setting the content as setContent() clears the Content-Type of the BodyPart
        reportPart.setHeader("Content-Type", unfoldHeaders ? MimeUtility.unfold(reportMultiPart.getContentType()) : reportMultiPart.getContentType());
        // Sign the data if needed
        if (signatureProtocol != null) {
            try {
                // The receiver of the original message is the sender of the MDN - sign with the receivers private key
                String x509_alias = (String) mdn.getPartnership().getSenderIDs().get("x509Alias");
                logger.info("x509_alias: {}", x509_alias);
                X509Certificate senderCert = cert.getX509Certificate(x509_alias);
                PrivateKey senderKey = cert.getPrivateKey(x509_alias);
                org.openas2.partner.Partnership p = mdn.getPartnership();
                String contentTxfrEncoding = p.getAttribute(org.openas2.partner.Partnership.PA_CONTENT_TRANSFER_ENCODING);
                boolean isRemoveCmsAlgorithmProtectionAttr = "true".equalsIgnoreCase(p.getAttribute(org.openas2.partner.Partnership.PA_REMOVE_PROTECTION_ATTRIB));
                if (contentTxfrEncoding == null) {
                    contentTxfrEncoding = Session.DEFAULT_CONTENT_TRANSFER_ENCODING;
                }
                // sign the data using CryptoHelper
                MimeBodyPart signedReport = AS2Util.getCryptoHelper().sign(reportPart, senderCert, senderKey, micAlg, contentTxfrEncoding, false, isRemoveCmsAlgorithmProtectionAttr);
                if (unfoldHeaders) {
                    signedReport.setHeader("Content-Type", MimeUtility.unfold(signedReport.getContentType()));
                    mdn.setHeader("Content-Type", MimeUtility.unfold(signedReport.getContentType()));
                }
                mdn.setData(signedReport);
            } catch (CertificateNotFoundException | KeyNotFoundException cnfe) {
                mdn.setData(reportPart);
            }
        } else {
            mdn.setData(reportPart);
        }
        mdn.setHeader("Content-Type", mdn.getData().getContentType());
    }

    public boolean isRequestingMDN(LinkedTreeMap headers) {
        String dnt = (String) headers.get("Disposition-Notification-To");
        String dno = (String) headers.get("Disposition-Notification-Options");
        return StringUtils.isNotBlank(dnt) || StringUtils.isNotBlank(dno);
    }

}
