package com.windingflow.lambda.pojo.annotation;

import java.lang.annotation.*;

/**
 * @author: admin
 * @date: 2023/4/12 16:29
 * @description:
 */
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
public @interface Ignored {

    boolean isIgnored() default true;

}
