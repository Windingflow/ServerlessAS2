package com.windingflow.lambda.pojo.dto;

import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * @author xiaojunfeng
 * @description
 * @date 2023/4/1
 */
public class Page<T> implements BasePage<T> {

    protected List<T> records = Collections.emptyList();

    protected Map<String, AttributeValue> exclusiveStartKey = null;

    private Integer size;

    @Override
    public BasePage<T> setRecords(List<T> records) {
        this.records = records;
        this.size = this.records.size();
        return this;
    }

    @Override
    public List<T> getRecords() {
        return this.records;
    }

    @Override
    public long getSize() {
        return this.size;
    }
    @Override
    public Map<String, AttributeValue> getExclusiveStartKey() {
        return this.exclusiveStartKey;
    }

    @Override
    public BasePage<T> setExclusiveStartKey(Map<String, AttributeValue> exclusiveStartKey) {
        this.exclusiveStartKey = exclusiveStartKey;
        return this;
    }

}
