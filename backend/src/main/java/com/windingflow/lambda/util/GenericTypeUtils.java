package com.windingflow.lambda.util;

import org.springframework.core.GenericTypeResolver;

/**
 * @author xiaojunfeng
 * @description
 * @date 2023/2/9
 */
public class GenericTypeUtils {

    public static Class<?>[] resolveTypeArguments(final Class<?> clazz, final Class<?> genericIfc) {
        return GenericTypeResolver.resolveTypeArguments(clazz, genericIfc);
    }

}
