package com.windingflow.lambda.handler;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.json.JSONUtil;
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.S3Event;
import com.amazonaws.services.lambda.runtime.events.models.s3.S3EventNotification;
import com.google.gson.JsonSyntaxException;
import com.windingflow.lambda.common.enums.AS2StatusEnum;
import com.windingflow.lambda.common.exception.AS2Exception;
import com.windingflow.lambda.pojo.Cert;
import com.windingflow.lambda.pojo.Partnership;
import com.windingflow.lambda.pojo.TrackLog;
import com.windingflow.lambda.util.CollectionUtils;
import com.windingflow.lambda.util.IOUtil;
import jakarta.inject.Named;
import lombok.extern.slf4j.Slf4j;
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
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * @author xiaojunfeng
 * @description
 * @date 2023/6/16
 */
@Named("As2S3EventLambda")
public class As2S3EventLambda extends AbstractSendLambda implements RequestHandler<S3Event, String>  {

    public static final String FILTER_EVENT = "ObjectCreated:Put";

    public As2S3EventLambda() {
        super();
    }

    @Override
    public String handleRequest(S3Event event, Context context) {
        List<S3EventNotification.S3EventNotificationRecord> records = event.getRecords();
        if (CollectionUtils.isNotEmpty(records)) {
            for (S3EventNotification.S3EventNotificationRecord record : records) {
                if (!FILTER_EVENT.equalsIgnoreCase(record.getEventName())) {
                    continue;
                }
                logger.info("Record is {}", gson.toJson(record));
                String srcBucket = record.getS3().getBucket().getName();
                String srcKey = record.getS3().getObject().getKey();
                String[] paths = srcKey.split("/");
                String partnerAs2Id = paths[2];
                String myAs2Id = paths[3];
                String box = paths[4];
                String fileName = paths[5];
                boolean needResend = false;
                String uuid = UUID.randomUUID().toString();
                if ("outbox".equals(box)) {
                    TrackLog trackLog = trackLogService.getByBucketNameAndKey(srcBucket, srcKey);
                    try {
                        Partnership partnership = partnershipService.getPartnershipByAs2Id(myAs2Id, partnerAs2Id);
                        if (trackLog == null) {
                            trackLog = new TrackLog();
                            trackLog.setId(uuid);
                            trackLog.setGmtCreate(DateUtil.parse(DateUtil.now()));
                        }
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
                        AS2Message msg = buildAs2Message(fileName, myAs2Id, partnerAs2Id, partnership);
                        // build up message data
                        byte[] byteBody = awsS3Component.getObjectStream(srcBucket, srcKey);

                        File tempFile = IOUtil.byte2File(byteBody, fileName);

                        trackLog.setBucketName(srcBucket);
                        trackLog.setEdiUrl(srcKey);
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
                        trackLog.setGmtModified(new Date());
                        trackLog.setGmtCreate(new Date());
                        trackLogService.save(trackLog);
                        if (needResend) {
                            // 重试
                            logger.info("trackLog is {}", JSONUtil.toJsonStr(trackLog));
                            sqsComponent.sendMessage(JSONUtil.toJsonStr(trackLog));
                        }
                    }
                }

            }
        }
        return "SUCCESS";
    }

}
