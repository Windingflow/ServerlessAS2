package com.windingflow.lambda.handler;

import ch.qos.logback.classic.Level;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import ch.qos.logback.classic.Logger;
import org.slf4j.LoggerFactory;


/**
 * @author: admin
 * @date: 2024/4/27 1:08
 * @description:
 */
public abstract class AbstractLogLambda {

    protected final Logger logger = (Logger) LoggerFactory.getLogger(this.getClass().getName());

    @ConfigProperty(name = "lambda.logger.level")
    String logLevel;

    public AbstractLogLambda() {
        if (logLevel != null) {
            // 根据环境变量设置日志级别
            logger.setLevel(Level.toLevel(logLevel));
        }
    }

}