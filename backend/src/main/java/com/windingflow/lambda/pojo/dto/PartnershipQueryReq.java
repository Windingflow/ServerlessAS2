package com.windingflow.lambda.pojo.dto;

import lombok.*;

/**
 * @author xiaojunfeng
 * @description
 * @date 2023/3/24
 */
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class PartnershipQueryReq extends BasePageQueryReq{

    private String myAs2Id;

    private String partnerAs2Id;

}
