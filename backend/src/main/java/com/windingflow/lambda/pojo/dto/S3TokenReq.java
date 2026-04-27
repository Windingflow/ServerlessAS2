package com.windingflow.lambda.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @author: admin
 * @date: 2023/9/28 13:19
 * @description:
 */
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class S3TokenReq {

    private String bucketName;

    private String key;

}