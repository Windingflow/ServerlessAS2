package com.windingflow.lambda.common.model;

import java.util.function.Function;

/**
 * @author xiaojunfeng
 * @description
 * @date 2023/1/5
 */
public abstract class AbstractDynamodbWrapper<T, Children extends AbstractDynamodbWrapper<T, Children>>
        extends AbstractWrapper<T, Function<T, ?>, Children>{
}
