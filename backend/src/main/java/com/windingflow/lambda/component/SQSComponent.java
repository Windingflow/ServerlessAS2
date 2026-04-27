package com.windingflow.lambda.component;

import io.quarkus.runtime.Startup;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import software.amazon.awssdk.services.sqs.SqsClient;

import java.util.concurrent.CompletableFuture;

/**
 * @author: admin
 * @date: 2023/9/26 12:11
 * @description:
 */
@Startup
@ApplicationScoped
@Slf4j
@Getter
public class SQSComponent {

    SqsClient sqsClient;

    @ConfigProperty(name = "sqs.as2.queue.retry.name")
    String queueName;

    @ConfigProperty(name = "sqs.as2.queue.retry.limit")
    Integer retryLimit;

    SQSComponent(SqsClient sqsClient) {
        this.sqsClient = sqsClient;
        // use completable future to load this.dynamoDbClient.listTables()
        CompletableFuture.runAsync(() -> {
            log.info("Constructor Initializing sqs client begin");
            this.sqsClient.listQueues();
            log.info("Constructor Initializing sqs client success");
        });
    }

    public String getQueueUrl() {
        log.info("try to get queueUrl : {}", queueName);
        return this.sqsClient.getQueueUrl(b -> b.queueName(queueName)).queueUrl();
    }

    public void sendMessage(String message) {
        this.sqsClient.sendMessage(b -> b.queueUrl(getQueueUrl()).messageBody(message));
    }

    public void sendMessage(String message, Integer delaySeconds) {
        this.sqsClient.sendMessage(b -> b.queueUrl(getQueueUrl()).messageBody(message).delaySeconds(delaySeconds));
    }

}