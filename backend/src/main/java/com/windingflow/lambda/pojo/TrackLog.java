package com.windingflow.lambda.pojo;

import cn.hutool.core.date.DateUtil;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.windingflow.lambda.common.model.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.util.Map;
import java.util.Optional;

/**
 * @author xiaojunfeng
 * @description
 * @date 2023/2/9
 */
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@ToString(callSuper = true)
@Slf4j
@Getter
public class TrackLog extends BaseEntity {

    public static final String TYPE_RECEIVE = "RECEIVE";

    public static final String TYPE_SEND = "SEND";

    private String id;

    private String myAs2Id;

    private String partnerAs2Id;

    private String myAs2Alias;

    private String partnerAs2Alias;

    private String bucketName;

    private String ediUrl;

    private String mdnUrl;

    private Integer status;

    private String errorMessage;

    /**
     * 1:send 2:receive
     */
    private String type;

    private Integer retryCount = 0;

    private String appIdAndStatus;

    private String appIdAndMyAs2Id;

    private String headers;

    private String body;


    public static TrackLog convert(Map<String, AttributeValue> item) {
        if (item != null && !item.isEmpty()) {
            log.info("item is {}", item);
            TrackLog trackLog = new TrackLog();
            trackLog.setId(item.get("id").s());
            trackLog.setTenantId(item.get("tenantId").s());
            trackLog.setMyAs2Id(item.get("myAs2Id").s());
            trackLog.setPartnerAs2Id(item.get("partnerAs2Id").s());
            trackLog.setMyAs2Alias(item.get("myAs2Alias").s());
            trackLog.setPartnerAs2Alias(item.get("partnerAs2Alias").s());
            trackLog.setTenantId(item.get("tenantId").s());
            trackLog.setAppId(item.get("appId").s());
            trackLog.setBucketName(Optional.ofNullable(item.get("bucketName")).orElse(AttributeValue.fromS("")).s());
            trackLog.setEdiUrl(Optional.ofNullable(item.get("ediUrl")).orElse(AttributeValue.fromS("")).s());
            trackLog.setMdnUrl(Optional.ofNullable(item.get("mdnUrl")).orElse(AttributeValue.fromS("")).s());
            trackLog.setStatus(Integer.valueOf(item.get("status").n()));
            trackLog.setErrorMessage(Optional.ofNullable(item.get("errorMessage")).orElse(AttributeValue.fromS("")).s());
            trackLog.setType(item.get("type").s());
            trackLog.setRetryCount(item.get("retryCount") != null ? Integer.valueOf(item.get("retryCount").n()) : null);
            trackLog.setGmtCreate(item.get("gmtCreate") != null ? DateUtil.date(Long.parseLong(item.get("gmtCreate").n())) : null);
            trackLog.setGmtModified(item.get("gmtModified") != null ? DateUtil.date(Long.parseLong(item.get("gmtModified").n())) : null);
            trackLog.setAppIdAndStatus(Optional.ofNullable(item.get("appIdAndStatus")).orElse(AttributeValue.fromS("")).s());
            trackLog.setAppIdAndMyAs2Id(Optional.ofNullable(item.get("appIdAndMyAs2Id")).orElse(AttributeValue.fromS("")).s());
            trackLog.setHeaders(Optional.ofNullable(item.get("headers")).orElse(AttributeValue.fromS("")).s());
            trackLog.setBody(Optional.ofNullable(item.get("body")).orElse(AttributeValue.fromS("")).s());
            return trackLog;
        }
        return null;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setMyAs2Id(String myAs2Id) {
        this.myAs2Id = myAs2Id;
        this.appIdAndMyAs2Id = getAppId() + "#" + getMyAs2Id();
    }

    public void setPartnerAs2Id(String partnerAs2Id) {
        this.partnerAs2Id = partnerAs2Id;
    }

    public void setMyAs2Alias(String myAs2Alias) {
        this.myAs2Alias = myAs2Alias;
    }

    public void setPartnerAs2Alias(String partnerAs2Alias) {
        this.partnerAs2Alias = partnerAs2Alias;
    }

    public void setBucketName(String bucketName) {
        this.bucketName = bucketName;
    }

    public void setEdiUrl(String ediUrl) {
        this.ediUrl = ediUrl;
    }

    public void setMdnUrl(String mdnUrl) {
        this.mdnUrl = mdnUrl;
    }

    public void setStatus(Integer status) {
        this.status = status;
        this.appIdAndStatus = getAppId() + "#" + getStatus();
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setRetryCount(Integer retryCount) {
        this.retryCount = retryCount;
    }

    public void setAppIdAndStatus(String appIdAndStatus) {
        this.appIdAndStatus = appIdAndStatus;
    }

    public void setAppIdAndMyAs2Id(String appIdAndMyAs2Id) {
        this.appIdAndMyAs2Id = appIdAndMyAs2Id;
    }

    public void setHeaders(String headers) {
        this.headers = headers;
    }

    public void setBody(String body) {
        this.body = body;
    }
}
