package com.myorg;

import software.constructs.Construct;

import java.util.Map;

/**
 * Centralized resource naming configuration.
 * All resource names follow the pattern: {prefix}-{env}-{region}[-{account}]
 */
public class ResourceNames {

    private final String env;
    private final String region;
    private final String account;

    // S3 Buckets (include account for global uniqueness)
    public final String sendBucket;
    public final String receiveBucket;
    public final String frontendBucket;

    // SQS Queues
    public final String sqsQueue;

    // DynamoDB Tables
    public final String tableAs2;
    public final String tablePartner;
    public final String tableCert;
    public final String tablePartnership;
    public final String tableTrackLog;

    // API Gateway
    public final String manageApi;
    public final String receiverApi;

    // Cognito
    public final String cognitoUserPool;
    public final String cognitoUserPoolClient;
    public final String cognitoAuthorizer;

    // Lambda Functions
    public final String lambdaManage;
    public final String lambdaReceiver;
    public final String lambdaS3Event;
    public final String lambdaSqsEvent;

    // Export suffix for CloudFormation
    public final String exportSuffix;

    public ResourceNames(Construct scope) {
        this.env = (String) scope.getNode().tryGetContext("env");
        this.region = (String) scope.getNode().tryGetContext("region");
        this.account = (String) scope.getNode().tryGetContext("account");

        // Common suffix for all resources: -{env}-{region}
        String suffix = "-" + env + "-" + region;
        this.exportSuffix = suffix;

        // S3 buckets: {name}-{env}-{region}-{account}
        this.sendBucket = "as2-send-bucket" + suffix + "-" + account;
        this.receiveBucket = "as2-receive-bucket" + suffix + "-" + account;
        this.frontendBucket = "as2-frontend-bucket" + suffix + "-" + account;

        // SQS queue: {name}-{env}-{region}
        this.sqsQueue = "as2-sqs-queue" + suffix;

        // DynamoDB tables: {name}-{env}-{region}
        this.tableAs2 = "as2-table-as2" + suffix;
        this.tablePartner = "as2-table-partner" + suffix;
        this.tableCert = "as2-table-cert" + suffix;
        this.tablePartnership = "as2-table-partnership" + suffix;
        this.tableTrackLog = "as2-table-tracklog" + suffix;

        // API Gateway: {name}-{env}-{region}
        this.manageApi = "as2-manage-api" + suffix;
        this.receiverApi = "as2-receiver-api" + suffix;

        // Cognito: {name}-{env}-{region}
        this.cognitoUserPool = "as2-cognito-user-pool" + suffix;
        this.cognitoUserPoolClient = "as2-cognito-user-pool-client" + suffix;
        this.cognitoAuthorizer = "as2-cognito-authorizer" + suffix;

        // Lambda Functions: {name}-{env}-{region}
        this.lambdaManage = "as2-lambda-manage" + suffix;
        this.lambdaReceiver = "as2-lambda-receiver" + suffix;
        this.lambdaS3Event = "as2-lambda-s3-event" + suffix;
        this.lambdaSqsEvent = "as2-lambda-sqs-event" + suffix;
    }

    public String getEnv() {
        return env;
    }

    public String getRegion() {
        return region;
    }

    public String getAccount() {
        return account;
    }

    /**
     * Returns environment variables map for Lambda functions with all resource references
     */
    public Map<String, String> getLambdaEnvironment(String deployLambda) {
        return Map.ofEntries(
                Map.entry("BUCKET_IN", sendBucket),
                Map.entry("BUCKET_OUT", receiveBucket),
                Map.entry("DEPLOY_LAMBDA", deployLambda),
                Map.entry("ENV", env),
                Map.entry("APP_QUEUE_NAME", sqsQueue),
                Map.entry("TABLE_AS2", tableAs2),
                Map.entry("TABLE_PARTNER", tablePartner),
                Map.entry("TABLE_CERT", tableCert),
                Map.entry("TABLE_PARTNERSHIP", tablePartnership),
                Map.entry("TABLE_TRACKLOG", tableTrackLog)
        );
    }

    /**
     * Returns environment variables map for AS2 Receiver Lambda (swapped buckets)
     */
    public Map<String, String> getReceiverLambdaEnvironment(String deployLambda) {
        return Map.ofEntries(
                Map.entry("BUCKET_IN", receiveBucket),
                Map.entry("BUCKET_OUT", sendBucket),
                Map.entry("DEPLOY_LAMBDA", deployLambda),
                Map.entry("ENV", env),
                Map.entry("APP_QUEUE_NAME", sqsQueue),
                Map.entry("TABLE_AS2", tableAs2),
                Map.entry("TABLE_PARTNER", tablePartner),
                Map.entry("TABLE_CERT", tableCert),
                Map.entry("TABLE_PARTNERSHIP", tablePartnership),
                Map.entry("TABLE_TRACKLOG", tableTrackLog)
        );
    }
}
