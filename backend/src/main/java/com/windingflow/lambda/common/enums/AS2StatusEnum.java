package com.windingflow.lambda.common.enums;

import lombok.Getter;

/**
 * @author xiaojunfeng
 * @description
 * @date 2023/2/9
 */
public enum AS2StatusEnum {

    /**
     * TODO 状态枚举值,考虑后面继续加
     */
    NORMAL("normal", "初始化", 1),
    WAIT_TO_DECRYPT_EDI("wait_to_decrypt_edi", "等待解密EDI", 11),
    DECRYPT_EDI_SUCCESSFULLY("decrypt_edi_successfully", "解密EDI成功", 12),
    SAVE_DECRYPT_EDI_2_S3_SUCCESSFULLY("save_decrypt_edi_2_s3_successfully", "存档EDI->S3成功", 13),
    CREATE_MDN_2_S3_SUCCESSFULLY("create_edi_2_s3_successfully", "生成mdn->S3成功", 14),
    SEND_MDN_SUCCESSFULLY("send_mdn_successfully", "发送mdn成功", 15),
    WAIT_TO_ENCRYPT_EDI("wait_to_encrypt_edi", "等待加密EDI", 21),
    SAVE_ORIGIN_EDI_2_S3_SUCCESSFULLY("save_origin_edi_2_s3_successfully", "存档EDI->S3成功", 22),
    ENCRYPT_EDI_SUCCESSFULLY("encrypt_edi_successfully", "加密EDI成功", 23),
    SEND_EDI_SUCCESSFULLY("send_edi_successfully", "发送EDI成功", 24),
    DECRYPT_MDN_SUCCESSFULLY("get_mdn_successfully", "解密mdn成功", 25),
    SAVE_DECRYPT_MDN_2_S3_SUCCESSFULLY("save_mdn_2_s3_successfully", "保存mdn->S3成功", 26),
    PARTNERSHIP_NOT_FOUND("partnership_not_found", "未找到partnership", 91),
    OPEN_AS2_EXCEPTION("open_as2_exception", "as2底层异常", 92),
    DECRYPT_EDI_ERROR("decrypt_edi_error", "解密EDI失败", 31),
    DECRYPT_MDN_ERROR("decrypt_mdn_error", "解密MDN失败", 32),
    ENCRYPT_EDI_ERROR("encrypt_edi_error", "加密EDI失败", 41),
    ENCRYPT_MDN_ERROR("encrypt_mdn_error", "加密MDN失败", 42),
    SEND_EDI_FAIL("send_edi_fail", "发送edi失败", 52),
    WAIT_FOR_MDN("waite_for_mdn", "等待mdn", 41),
    PARSE_EDI_SUCCESSFULLY("parse_edi_successfully", "edi转换成json成功", 60),
    PARSE_EDI_ERROR("parse_edi_error", "edi转换成json失败", 61),
    TRANSFORM_TO_EDI_SUCCESSFULLY("transform_to_edi_successfully", "json转换成edi成功", 70),
    TRANSFORM_TO_EDI_PARTNERSHIP_NOT_EXISTS("transform_to_edi_partnership_not_exists", "partnership不存在", 71),
    TRANSFORM_TO_EDI_ERROR("transform_to_edi_error", "json转换成edi失败", 72),
    ERROR("error", "未知异常", 99),
    AS2_EXCEPTION("as2_exception", "AS2相关处理异常", 999);

    @Getter
    private String code;

    @Getter
    private String label;

    @Getter
    private Integer value;


    AS2StatusEnum(String code, String label, Integer value) {
        this.code = code;
        this.label = label;
        this.value = value;
    }

    public static AS2StatusEnum getByCode(String value) {
        AS2StatusEnum statusEnum = null;
        for (AS2StatusEnum item : values()) {
            if (item.getCode().equals(value)) {
                statusEnum = item;
                break;
            }
        }
        return statusEnum;
    }
    public static AS2StatusEnum getByValue(Integer value) {
        AS2StatusEnum statusEnum = null;
        for (AS2StatusEnum item : values()) {
            if (item.getValue().equals(value)) {
                statusEnum = item;
                break;
            }
        }
        return statusEnum;
    }



}
