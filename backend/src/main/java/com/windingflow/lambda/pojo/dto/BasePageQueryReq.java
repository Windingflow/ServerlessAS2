package com.windingflow.lambda.pojo.dto;

import lombok.Data;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author xiaojunfeng
 * @description
 * @date 2023/3/24
 */
@Data
public class BasePageQueryReq {

    private String tenantId;

    private String appId;

    private Integer limit;

    private Map<String, Object> exclusiveStartKey;

    public Map<String, AttributeValue> convertExclusiveStartKey() {
        if (this.exclusiveStartKey == null) {
            return null;
        }
        return convert(this.exclusiveStartKey);
    }

    public Map<String, AttributeValue> convert(Map<String, Object> map) {
        Map<String, AttributeValue> convertedMap = new HashMap<>();

        map.forEach((key, value) -> {
            if (value == null) {
                convertedMap.put(key, AttributeValue.builder().nul(true).build());
            } else if (value instanceof String) {
                convertedMap.put(key, AttributeValue.builder().s((String) value).build());
            } else if (value instanceof Number) {
                if (value instanceof Byte || value instanceof Short || value instanceof Integer) {
                    convertedMap.put(key, AttributeValue.builder().n(String.valueOf(((Number) value).intValue())).build());
                } else if (value instanceof Long) {
                    convertedMap.put(key, AttributeValue.builder().n(String.valueOf(((Number) value).longValue())).build());
                } else if (value instanceof Float || value instanceof Double) {
                    convertedMap.put(key, AttributeValue.builder().n(String.valueOf(((Number) value).doubleValue())).build());
                } else if (value instanceof BigDecimal) {
                    convertedMap.put(key, AttributeValue.builder().n(((BigDecimal) value).toString()).build());
                } else {
                    throw new IllegalArgumentException("Unsupported Number type: " + value.getClass().getSimpleName());
                }
            } else if (value instanceof Boolean) {
                convertedMap.put(key, AttributeValue.builder().bool((Boolean) value).build());
            } else if (value instanceof byte[]) {
                convertedMap.put(key, AttributeValue.builder().b(SdkBytes.fromByteArray((byte[]) value)).build());
            } else if (value instanceof Map) {
                Map<String, AttributeValue> innerMap = convert((Map<String, Object>) value);
                convertedMap.put(key, AttributeValue.builder().m(innerMap).build());
            } else if (value instanceof Iterable) {
                List<AttributeValue> list = new ArrayList<>();
                for (Object element : (Iterable<?>) value) {
                    if (element instanceof Map) {
                        list.add(AttributeValue.builder().m(convert((Map<String, Object>) element)).build());
                    } else {
                        list.add(convertPrimitive(element));
                    }
                }
                convertedMap.put(key, AttributeValue.builder().l(list).build());
            } else {
                // handle other complex types
                throw new IllegalArgumentException("Unsupported type: " + value.getClass().getSimpleName());
            }
        });

        return convertedMap;
    }

    private AttributeValue convertPrimitive(Object value) {
        if (value instanceof String) {
            return AttributeValue.builder().s((String) value).build();
        } else if (value instanceof Number) {
            if (value instanceof Byte || value instanceof Short || value instanceof Integer) {
                return AttributeValue.builder().n(String.valueOf(((Number) value).intValue())).build();
            } else if (value instanceof Long) {
                return AttributeValue.builder().n(String.valueOf(((Number) value).longValue())).build();
            } else if (value instanceof Float || value instanceof Double) {
                return AttributeValue.builder().n(String.valueOf(((Number) value).doubleValue())).build();
            } else if (value instanceof BigDecimal) {
                return AttributeValue.builder().n(((BigDecimal) value).toString()).build();
            } else {
                throw new IllegalArgumentException("Unsupported Number type: " + value.getClass().getSimpleName());
            }
        } else if (value instanceof Boolean) {
            return AttributeValue.builder().bool((Boolean) value).build();
        } else if (value instanceof byte[]) {
            return AttributeValue.builder().b(SdkBytes.fromByteArray((byte[]) value)).build();
        } else {
            // handle other primitive types
            throw new IllegalArgumentException("Unsupported primitive type: " + value.getClass().getSimpleName());
        }
    }

}
