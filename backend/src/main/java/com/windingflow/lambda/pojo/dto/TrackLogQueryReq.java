package com.windingflow.lambda.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @author: admin
 * @date: 2023/9/24 21:32
 * @description:
 */
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class TrackLogQueryReq extends BasePageQueryReq{

    private String id;

    private Integer status;

    private String myAs2Id;

    private Long start;

    private Long end;

    private String appIdAndStatus;

    private String appIdAndMyAs2Id;

}