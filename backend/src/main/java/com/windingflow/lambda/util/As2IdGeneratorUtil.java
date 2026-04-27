package com.windingflow.lambda.util;

import java.util.Random;

/**
 * @author xiaojunfeng
 * @description
 * @date 2023/2/24
 */
public class As2IdGeneratorUtil {

    static final Random RANDOM = new Random();

    public static String generate(String alias) {
        return alias + "-" + RANDOM.nextInt(6);
    }

}
