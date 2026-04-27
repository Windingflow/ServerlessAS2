package com.windingflow.lambda.pojo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.windingflow.lambda.common.model.BaseEntity;
import lombok.*;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.util.Map;

/**
 * @author xiaojunfeng
 * @description
 * @date 2023/2/24
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class Partner extends BaseEntity {

    private String as2Id;

    private String tenantId;

    private String as2Alias;

    private String email;

    private String name;

    private Integer status;

    public static Partner convert(Map<String, AttributeValue> item) {
        if (item != null && !item.isEmpty()) {
            Partner obj = new Partner();
            obj.setTenantId(item.get("tenantId").s());
            obj.setAppId(item.get("appId").s());
            obj.setUid(item.get("uid").s());
            obj.setAs2Id(item.get("as2Id").s());
            obj.setAs2Alias(item.get("as2Alias").s());
            obj.setEmail(item.get("email").s());
            obj.setName(item.get("name").s());
            obj.setStatus(Integer.parseInt(item.get("status").n()));
            return obj;
        }
        return null;
    }

}
