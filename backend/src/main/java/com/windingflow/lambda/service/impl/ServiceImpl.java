package com.windingflow.lambda.service.impl;

import cn.hutool.core.date.DateTime;
import com.windingflow.lambda.common.exception.AS2Exception;
import com.windingflow.lambda.common.model.DynamodbWrapper;
import com.windingflow.lambda.common.model.StatusCode;
import com.windingflow.lambda.component.DynamodDBComponent;
import com.windingflow.lambda.pojo.annotation.Ignored;
import com.windingflow.lambda.pojo.dto.Page;
import com.windingflow.lambda.service.BaseDynamodbService;
import com.windingflow.lambda.util.ReflectionKit;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import software.amazon.awssdk.services.dynamodb.model.*;

import java.lang.reflect.Field;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author xiaojunfeng
 * @description
 * @date 2022/12/31
 */
@Slf4j
public abstract class ServiceImpl<T> implements BaseDynamodbService<T> {

    @ConfigProperty(name = "quarkus.dynamodb.aws.env")
    String env;

    @Inject
    protected DynamodDBComponent dynamodDBComponent;
    protected Class<T> entityClass = this.currentModelClass();

    protected String[] columns;

    protected List<Field> fieldList;

    private Class<T> currentModelClass() {
        return (Class<T>) ReflectionKit.getSuperClassGenericType(this.getClass(), ServiceImpl.class, 0);
    }

    public ServiceImpl() {
        this.fieldList = ReflectionKit.getFieldList(entityClass);
        this.columns = this.fieldList.stream().map(Field::getName).toArray(String[]::new);
        this.registerConvertFunction();
    }

    protected Function<Map, T> convertFunction;

    public abstract String getTableName();


    public String[] getAllColumns() {
        return this.columns;
    }

    public abstract void registerConvertFunction() throws AS2Exception;

    public List<T> findAll() {
        return dynamodDBComponent.scanPaginator(scanRequest()).items().stream().map(convertFunction).collect(Collectors.toList());
    }

    protected GetItemRequest getRequest(DynamodbWrapper<T> dynamodbWrapper) {
        return GetItemRequest.builder()
                .tableName(getTableName())
                .key(dynamodbWrapper.build())
                .attributesToGet(getAllColumns())
                .consistentRead(false)
                .build();
    }

    protected PutItemRequest putRequest(T data) {
        Map<String, AttributeValue> item = packValueMap(data);
        return PutItemRequest.builder()
                .tableName(getTableName())
                .item(item)
                .build();
    }

    protected QueryRequest queryRequest(DynamodbWrapper<T> dynamodbWrapper) {
        log.info("KeyConditionExpression: {}", dynamodbWrapper.getKeyConditionExpression());
        log.info("ExpressionAttributeValues: {}", dynamodbWrapper.getExpressionAttributeValues());
        log.info("ExclusiveStartKey: {}", dynamodbWrapper.getExclusiveStartKey());
        return QueryRequest.builder()
                .tableName(getTableName())
                .indexName(dynamodbWrapper.getIndexName())
                .keyConditionExpression(dynamodbWrapper.getKeyConditionExpression())
                .expressionAttributeValues(dynamodbWrapper.getExpressionAttributeValues())
                .exclusiveStartKey(dynamodbWrapper.getExclusiveStartKey())
                .limit(dynamodbWrapper.getLimit()).build();
    }

    protected Map<String, AttributeValue> packValueMap(T data) {
        Map<String, AttributeValue> item = new HashMap<>();
        try {
            for (Field field : fieldList) {
                Ignored ignored = field.getAnnotation(Ignored.class);
                if (ignored == null || !ignored.isIgnored()) {
                    Optional.ofNullable(ReflectionKit.getFieldValue(data, field.getName())).ifPresent(v -> {
                        item.put(field.getName(), createValue(v));
                    });
                }
            }
        } catch (IllegalAccessException e) {
            throw new AS2Exception(StatusCode.UNKNOWN_EXCEPTION);
        }
        return item;
    }


    private Map<String, AttributeValueUpdate> packUpdateValueMap(Set<String> keySet, T data) {
        Map<String, AttributeValueUpdate> item = new HashMap<>();
        try {
            for (Field field : fieldList) {
                if (!keySet.contains(field.getName())) {
                    Optional.ofNullable(ReflectionKit.getFieldValue(data, field.getName())).ifPresent(v -> {
                        item.put(field.getName(), AttributeValueUpdate.builder()
                                .value(createValue(v)).action(AttributeAction.PUT).build());
                    });
                }
            }
        } catch (IllegalAccessException e) {
            throw new AS2Exception(StatusCode.UNKNOWN_EXCEPTION);
        }
        return item;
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
        } else if (Date.class.equals(value.getClass()) || DateTime.class.equals(value.getClass())) {
            return AttributeValue.builder().n(String.valueOf(((Date) value).getTime())).build();
        }
        return AttributeValue.builder().s(value.toString()).build();
    }

    public T get(DynamodbWrapper<T> dynamodbWrapper) {
        GetItemResponse response = dynamodDBComponent.getItem(getRequest(dynamodbWrapper));
        return convertFunction.apply(response.item());
    }

    public PutItemResponse save(T data) {
        PutItemRequest request = putRequest(data);
        return dynamodDBComponent.putItem(request);
    }

    public UpdateItemResponse update(DynamodbWrapper<T> dynamodbWrapper, T data) {
        Map<String, AttributeValue> keyMap = dynamodbWrapper.build();
        UpdateItemRequest request = UpdateItemRequest.builder()
                .tableName(getTableName())
                .key(keyMap)
                .attributeUpdates(packUpdateValueMap(keyMap.keySet(), data)).build();
        return dynamodDBComponent.updateItem(request);
    }

    public Page<T> page(DynamodbWrapper<T> dynamodbWrapper) {
        QueryRequest queryRequest = queryRequest(dynamodbWrapper);
        log.info("queryRequest is {}", queryRequest);
        QueryResponse response = dynamodDBComponent.query(queryRequest);
        List<T> data = response.items().stream().map(i -> {
            return convertFunction.apply(i);
        }).collect(Collectors.toList());
        Page<T> page = new Page<T>();
        page.setRecords(data);
        page.setExclusiveStartKey(response.lastEvaluatedKey());
        return page;
    }


}
