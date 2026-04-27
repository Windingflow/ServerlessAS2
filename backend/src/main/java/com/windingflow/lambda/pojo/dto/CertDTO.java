package com.windingflow.lambda.pojo.dto;

import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/**
 * @author xiaojunfeng
 * @description
 * @date 2023/2/21
 */
@Data
public class CertDTO {

    private String tenantId;

    private String myAs2Id;

    private String partnerAs2Id;

    private String password;

    private String p12Cert;

    private String privateKeyAlias;

    private String alias;

    private String certificate;

    private String importCertBase64;

    public void cleanBase64() {
        if (StringUtils.isNotEmpty(this.certificate)) {
            this.certificate = this.certificate.replaceFirst("^data:[^;]+;base64,", "");
        }
        if (StringUtils.isNotEmpty(this.importCertBase64)) {
            this.importCertBase64 = this.importCertBase64.replaceFirst("^data:[^;]+;base64,", "");
        }
    }

}
