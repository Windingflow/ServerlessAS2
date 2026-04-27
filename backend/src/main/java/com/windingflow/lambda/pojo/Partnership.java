package com.windingflow.lambda.pojo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.windingflow.lambda.common.model.BaseEntity;
import lombok.*;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * @author xiaojunfeng
 * @description
 * @date 2022/12/31
 */
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@ToString(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class Partnership extends BaseEntity {

    private String tenantId;

    private String myAs2Id;

    private String partnerAs2Id;

    private String myName;

    private String partnerName;

    private String myAs2Alias;

    private String partnerAs2Alias;

    private String myAs2Email;

    private String partnerAs2Email;

    private String as2Url;

    private String contentTransferEncoding;

    private String compression;

    private String subject;

    private String as2MdnTo;

    private String as2MdnOptions;

    private String as2ReceiptOption;

    private String encrypt;

    private String sign;

    private String resendMaxRetries;

    private String preventCanonicalizationForMic = "false";

    private String renameDigestToOldName = "false";

    private String removeCmsAlgorithmProtectionAttrib = "true";

    private String eleDelimiter = "*";

    private String segDelimiter = "~";

    private String certificate;

    private String schema;

    private boolean enableParse = true;


    public static Partnership convert(Map<String, AttributeValue> item) {
        if (item != null && !item.isEmpty()) {
            Partnership partnership = new Partnership();
            partnership.setTenantId(item.get("tenantId").s());
            partnership.setAppId(item.get("appId").s());
            partnership.setUid(item.get("uid").s());
            partnership.setMyAs2Id(item.get("myAs2Id").s());
            partnership.setPartnerAs2Id(item.get("partnerAs2Id").s());
            partnership.setMyName(Optional.ofNullable(item.get("myName")).orElse(AttributeValue.fromS("")).s());
            partnership.setPartnerName(Optional.ofNullable(item.get("partnerName")).orElse(AttributeValue.fromS("")).s());
            partnership.setMyAs2Alias(item.get("myAs2Alias").s());
            partnership.setPartnerAs2Alias(item.get("partnerAs2Alias").s());
            partnership.setMyAs2Email(item.get("myAs2Email").s());
            partnership.setPartnerAs2Email(item.get("partnerAs2Email").s());
            partnership.setAs2Url(Optional.ofNullable(item.get("as2Url")).orElse(AttributeValue.fromS("")).s());
            partnership.setContentTransferEncoding(Optional.ofNullable(item.get("contentTransferEncoding")).orElse(AttributeValue.fromS("")).s());
            partnership.setCompression(Optional.ofNullable(item.get("compression")).orElse(AttributeValue.fromS("")).s());
            partnership.setSubject(Optional.ofNullable(item.get("subject")).orElse(AttributeValue.fromS("")).s());
            partnership.setAs2MdnTo(Optional.ofNullable(item.get("as2MdnTo")).orElse(AttributeValue.fromS("")).s());
            partnership.setAs2MdnOptions(Optional.ofNullable(item.get("as2MdnOptions")).orElse(AttributeValue.fromS("")).s());
            partnership.setAs2ReceiptOption(Optional.ofNullable(item.get("as2ReceiptOption")).orElse(AttributeValue.fromS("")).s());
            partnership.setEncrypt(Optional.ofNullable(item.get("encrypt")).orElse(AttributeValue.fromS("")).s());
            partnership.setSign(Optional.ofNullable(item.get("sign")).orElse(AttributeValue.fromS("")).s());
            partnership.setResendMaxRetries(Optional.ofNullable(item.get("resendMaxRetries")).orElse(AttributeValue.fromS("")).s());
            partnership.setPreventCanonicalizationForMic(Optional.ofNullable(item.get("preventCanonicalizationForMic")).orElse(AttributeValue.fromS("")).s());
            partnership.setRenameDigestToOldName(Optional.ofNullable(item.get("renameDigestToOldName")).orElse(AttributeValue.fromS("")).s());
            partnership.setRemoveCmsAlgorithmProtectionAttrib(Optional.ofNullable(item.get("removeCmsAlgorithmProtectionAttrib")).orElse(AttributeValue.fromS("")).s());
            partnership.setEleDelimiter(Optional.ofNullable(item.get("eleDelimiter")).orElse(AttributeValue.fromS("")).s());
            partnership.setSegDelimiter(Optional.ofNullable(item.get("segDelimiter")).orElse(AttributeValue.fromS("")).s());
            partnership.setSchema(Optional.ofNullable(item.get("schema")).orElse(AttributeValue.fromS("")).s());
            partnership.setEnableParse(Optional.ofNullable(item.get("enableParse")).orElse(AttributeValue.fromBool(true)).bool());
            return partnership;
        }
        return null;
    }

    public Map<String, String> generateMap(boolean from) {
        Map<String, String> map = new HashMap<>(8);
        if (from) {
            map.put("name", this.myName);
            map.put("as2Id", this.myAs2Id);
            map.put("x509Alias", this.myAs2Alias);
            map.put("email", this.myAs2Email);
            map.put("as2_id", this.myAs2Id);
        } else {
            map.put("name", this.partnerName);
            map.put("as2Id", this.partnerAs2Id);
            map.put("x509Alias", this.partnerAs2Alias);
            map.put("email", this.partnerAs2Email);
            map.put("as2_id", this.partnerAs2Id);
        }
        return map;
    }


}
