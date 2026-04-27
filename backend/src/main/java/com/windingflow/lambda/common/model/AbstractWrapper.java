package com.windingflow.lambda.common.model;

import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * @author xiaojunfeng
 * @description
 * @date 2023/1/5
 */
public abstract class AbstractWrapper<T, R, Children extends AbstractWrapper<T, R, Children>> {

    protected final Children typedThis = (Children) this;

    protected Map<String, AttributeValue> keyMap;

    protected StringBuilder conditionBuffer = new StringBuilder();

    public AbstractWrapper() {
        this.keyMap = new HashMap<String, AttributeValue>();
    }

    public Map<String, AttributeValue> exclusiveStartKey = null;

    public Integer limit;

    public String indexName;

    public Children eq(R column, Object value) {
        keyMap.put(columnToString(column), AttributeValue.builder().s(value.toString()).build());
        return typedThis;
    }

    public Children eq(String column, Object value) {
        keyMap.put(column, AttributeValue.builder().s(value.toString()).build());
        return typedThis;
    }

    private void buildNamesAndExpressions(String key, Object value, String operator) {
        keyMap.put(":" + key, createValue(value));
        conditionBuffer.append(key).append(" ").append(operator).append(" :").append(key);
    }

    public Children indexName(String indexName) {
        setIndexName(indexName);
        return typedThis;
    }

    public Children keq(String key, Object value) {
        buildNamesAndExpressions(key, value, "=");
        return typedThis;
    }

    public Children kgte(String key, Object value) {
        buildNamesAndExpressions(key, value, ">=");
        return typedThis;
    }

    public Children klte(String key, Object value) {
        buildNamesAndExpressions(key, value, "<=");
        return typedThis;
    }

    public Children beginsWith(String key, Object value) {
        keyMap.put(":" + key, createValue(value));
        conditionBuffer.append("begins_with(").append(key).append(", :").append(key).append(")");
        return typedThis;
    }

    public Children between(String key, String startField, String endField, Object startValue, Object endValue) {
        String startFieldStr = ":" + startField;
        String endFieldStr = ":" + endField;
        keyMap.put(startFieldStr, AttributeValue.builder().n(startValue.toString()).build());
        keyMap.put(endFieldStr, AttributeValue.builder().n(endValue.toString()).build());
        conditionBuffer.append(key).append(" between").append(startFieldStr).append(" and ").append(endFieldStr);
        return typedThis;
    }

    public Children and() {
        conditionBuffer.append(" and ");
        return typedThis;
    }

    public Children or() {
        conditionBuffer.append(" or ");
        return typedThis;
    }

    public Children limit(Integer limit) {
        this.limit = limit;
        return typedThis;
    }

    public Children exclusiveStartKey(Map<String, AttributeValue> exclusiveStartKey) {
        this.exclusiveStartKey = exclusiveStartKey;
        return typedThis;
    }

    public void setIndexName(String indexName) {
        this.indexName = indexName;
    }

    public String getIndexName() {
        return this.indexName;
    }

    public Integer getLimit() {
        return limit;
    }

    public String getKeyConditionExpression() {
        return conditionBuffer.toString();
    }

    public Map<String, AttributeValue> getExpressionAttributeValues() {
        return keyMap;
    }

    public Map<String, AttributeValue> getExclusiveStartKey() {
        return exclusiveStartKey;
    }

    private String columnToString(R column) {
        return (String) column;
    }

    public Map<String, AttributeValue> build() {
        return keyMap;
    }


    private AttributeValue createValue(Object value) {
        if (String.class.equals(value.getClass())) {
            return AttributeValue.builder().s((String) value).build();
        } else if (Integer.class.equals(value.getClass())) {
            return AttributeValue.builder().n(String.valueOf(value)).build();
        } else if (Long.class.equals(value.getClass())) {
            return AttributeValue.builder().n(String.valueOf(value)).build();
        } else if (Boolean.class.equals(value.getClass())) {
            return AttributeValue.builder().bool((Boolean) value).build();
        } else if (Float.class.equals(value.getClass())) {
            return AttributeValue.builder().n(String.valueOf(value)).build();
        } else if (Double.class.equals(value.getClass())) {
            return AttributeValue.builder().n(String.valueOf(value)).build();
        } else if (Date.class.equals(value.getClass())) {
            return AttributeValue.builder().n(String.valueOf(((Date) value).getTime())).build();
        }
        return AttributeValue.builder().s(value.toString()).build();
    }

}
