package com.windingflow.lambda.component;

import io.quarkus.runtime.Startup;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.*;
import software.amazon.awssdk.services.dynamodb.paginators.ScanIterable;

import java.util.concurrent.CompletableFuture;

/**
 * @author xiaojunfeng
 * @description
 * @date 2023/7/9
 */
@Startup
@ApplicationScoped
@Slf4j
public class DynamodDBComponent {

    DynamoDbClient dynamoDbClient;

    DynamodDBComponent(DynamoDbClient dynamoDbClient) {
        this.dynamoDbClient = dynamoDbClient;
        // use completable future to load this.dynamoDbClient.listTables()
        CompletableFuture.runAsync(() -> {
            log.info("Constructor Initializing dynamoDb client begin");
            this.dynamoDbClient.listTables();
            log.info("Constructor Initializing dynamoDb client success");
        });
    }


    public ScanIterable scanPaginator(ScanRequest scanRequest) {
        return this.dynamoDbClient.scanPaginator(scanRequest);
    }

    public GetItemResponse getItem(GetItemRequest request) {
        return this.dynamoDbClient.getItem(request);
    }

    public PutItemResponse putItem(PutItemRequest request) {
        return this.dynamoDbClient.putItem(request);
    }

    public UpdateItemResponse updateItem(UpdateItemRequest request) {
        return this.dynamoDbClient.updateItem(request);
    }

    public QueryResponse query(QueryRequest queryRequest) {
        return this.dynamoDbClient.query(queryRequest);
    }
}
