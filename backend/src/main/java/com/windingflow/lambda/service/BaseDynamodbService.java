package com.windingflow.lambda.service;

import software.amazon.awssdk.services.dynamodb.model.ScanRequest;

/**
 * @author xiaojunfeng
 * @description
 * @date 2023/1/5
 */
public interface BaseDynamodbService<T> {

    String getTableName();

    String[] getAllColumns();

    void registerConvertFunction();

    default ScanRequest scanRequest() {
        return scanRequest(getAllColumns());
    }

    default ScanRequest scanRequest(String... columns) {
        return ScanRequest.builder().tableName(getTableName()).attributesToGet(columns).build();
    }


}
