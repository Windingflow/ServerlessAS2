package com.windingflow.lambda.handler;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import com.windingflow.lambda.common.enums.AS2StatusEnum;
import com.windingflow.lambda.common.exception.AS2Exception;
import com.windingflow.lambda.pojo.Cert;
import com.windingflow.lambda.pojo.Partnership;
import com.windingflow.lambda.pojo.TrackLog;
import com.windingflow.lambda.util.CollectionUtils;
import com.windingflow.lambda.util.IOUtil;
import jakarta.inject.Named;
import org.apache.commons.lang3.StringUtils;
import org.openas2.OpenAS2Exception;
import org.openas2.message.AS2Message;
import org.openas2.message.Message;
import org.openas2.params.CompositeParameters;
import org.openas2.params.InvalidParameterException;
import org.openas2.params.MessageParameters;
import org.openas2.params.ParameterParser;

import javax.activation.FileDataSource;
import javax.mail.internet.MimeBodyPart;
import java.io.File;
import java.util.List;

/**
 * @author: admin
 * @date: 2023/9/21 13:29
 * @description:
 */
@Named("As2SQSEventLambda")
public class As2SQSEventLambda extends AbstractSendLambda implements RequestHandler<SQSEvent, String> {

    public static final Integer DELAY_SECONDS_UNIT = 60;

    public As2SQSEventLambda() {
        super();
    }

    @Override
    public String handleRequest(SQSEvent event, Context context) {
        List<SQSEvent.SQSMessage> records = event.getRecords();
        if (CollectionUtils.isNotEmpty(records)) {
            Integer maxRetry = sqsComponent.getRetryLimit();
            for (SQSEvent.SQSMessage record : records) {
                String body = record.getBody();
                boolean needResend = false;
                TrackLog trackLog = new TrackLog();
                try {
                    logger.info("Receive message is {}", body);
                    JsonObject jsonObject = JsonParser.parseString(body).getAsJsonObject();
                    trackLog = trackLogService.getById(jsonObject.get("id").getAsString());
                    logger.info("trackLog:{}", trackLog);
                    String srcKey = trackLog.getEdiUrl();
                    String srcBucket = trackLog.getBucketName();
                    String[] paths = srcKey.split("/");
                    String partnerAs2Id = paths[2];
                    String myAs2Id = paths[3];
                    String box = paths[4];
                    String fileName = paths[5];
                    Partnership partnership = partnershipService.getPartnershipByAs2Id(myAs2Id, partnerAs2Id);
                    if (StringUtils.isNotEmpty(partnership.getResendMaxRetries())) {
                        maxRetry = Integer.valueOf(partnership.getResendMaxRetries());
                    }
                    // fullfill tracklog data
                    trackLog.setStatus(AS2StatusEnum.WAIT_TO_ENCRYPT_EDI.getValue());
                    // Build up AS2Message
                    AS2Message msg = buildAs2Message(fileName, myAs2Id, partnerAs2Id, partnership);
                    // build up message data
                    byte[] byteBody = awsS3Component.getObjectStream(srcBucket, srcKey);

                    File tempFile = IOUtil.byte2File(byteBody, fileName);
                    trackLog.setStatus(AS2StatusEnum.SAVE_ORIGIN_EDI_2_S3_SUCCESSFULLY.getValue());
                    buildMessageData(msg, new FileDataSource(tempFile), "application/EDI-X12");
                    // Load Cert
                    Cert cert = certService.getCertByAs2Id(myAs2Id, partnerAs2Id);
                    updatePartnership(partnership, msg);
                    // generate msg to send
                    MimeBodyPart securedData = encryptData(msg, cert);
                    trackLog.setStatus(AS2StatusEnum.ENCRYPT_EDI_SUCCESSFULLY.getValue());

                    String url = msg.getPartnership().getAttribute(org.openas2.partner.Partnership.PA_AS2_URL);
                    CompositeParameters params = new CompositeParameters(false).add("msg", new MessageParameters(msg));
                    url = ParameterParser.parse(url, params);

                    msg.setOption("STATE", Message.MSG_STATE_SEND_START);
                    sendMessage(url, msg, securedData, cert, trackLog, partnership);
                } catch (IllegalStateException | JsonSyntaxException | InvalidParameterException exception) {
                    logger.error("IllegalStateException | JsonSyntaxException | InvalidParameterException Exception: ", exception);
                    trackLog.setErrorMessage(exception.getMessage());
                    trackLog.setStatus(AS2StatusEnum.ERROR.getValue());
                    needResend = true;
                } catch (AS2Exception as2Exception) {
                    logger.error("AS2 Exception: ", as2Exception);
                    trackLog.setErrorMessage(as2Exception.getMessage());
                    trackLog.setStatus(AS2StatusEnum.AS2_EXCEPTION.getValue());
                    needResend = true;
                } catch (OpenAS2Exception openAS2Exception) {
                    logger.error("OpenAS2 Exception: ", openAS2Exception);
                    trackLog.setErrorMessage(openAS2Exception.getMessage());
                    trackLog.setStatus(AS2StatusEnum.OPEN_AS2_EXCEPTION.getValue());
                    needResend = true;
                }  catch (Exception e) {
                    logger.error("Exception: ", e);
                    trackLog.setErrorMessage(e.getMessage());
                    trackLog.setStatus(AS2StatusEnum.ERROR.getValue());
                    needResend = true;
                } finally {
                    if (needResend) {
                        if (trackLog.getRetryCount() < maxRetry) {
                            trackLog.setRetryCount(trackLog.getRetryCount() + 1);
                            // 重试
                            sqsComponent.sendMessage(gson.toJson(trackLog), DELAY_SECONDS_UNIT * trackLog.getRetryCount());
                        }
                    }
                    logger.info("TrackLog is {}", trackLog);
                    trackLogService.save(trackLog);
                }
            }
        }
        return null;
    }
}