package com.windingflow.lambda.pojo.dto;

import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

import static java.util.stream.Collectors.toList;

/**
 * @author xiaojunfeng
 * @description
 * @date 2023/3/31
 */
public interface BasePage<T> {

    BasePage<T> setRecords(List<T> records);

    List<T> getRecords();

    long getSize();

    Map<String, AttributeValue> getExclusiveStartKey();

    BasePage<T> setExclusiveStartKey(Map<String, AttributeValue> current);

    default <R> BasePage<R> convert(Function<? super T, ? extends R> mapper) {
        List<R> collect = this.getRecords().stream().map(mapper).collect(toList());
        return ((BasePage<R>) this).setRecords(collect);
    }

}
