package com.myorg;

import software.amazon.awscdk.CfnOutput;
import software.amazon.awscdk.Duration;
import software.amazon.awscdk.Stack;
import software.amazon.awscdk.StackProps;
import software.amazon.awscdk.services.iam.ManagedPolicy;
import software.amazon.awscdk.services.lambda.Code;
import software.amazon.awscdk.services.lambda.Function;
import software.amazon.awscdk.services.lambda.Runtime;
import software.amazon.awscdk.services.lambda.SnapStartConf;
import software.amazon.awscdk.services.s3.Bucket;
import software.amazon.awscdk.services.s3.EventType;
import software.amazon.awscdk.services.s3.notifications.LambdaDestination;
import software.constructs.Construct;

import java.util.Objects;

public class S3EventLambdaStack extends Stack {

    public S3EventLambdaStack(final Construct scope, final String id) {
        this(scope, id, null);
    }

    public S3EventLambdaStack(final Construct scope, final String id, final StackProps props) {

        super(scope, id, props);

        ResourceNames names = new ResourceNames(this);

        // Define the S3 bucket to store Lambda artifacts if needed (optional)
        Bucket s3Bucket = Bucket.Builder.create(this, "SendBucket")
                .bucketName(names.sendBucket)
                .build();

        Bucket s3ReceiveBucket = Bucket.Builder.create(this, "ReceiveBucket")
                .bucketName(names.receiveBucket)
                .build();

        // Define the Lambda function with the Quarkus package (JAR or native binary)
        Function quarkusLambda = Function.Builder.create(this, "As2S3EventLambda")
                .functionName(names.lambdaS3Event)
                .runtime(Runtime.JAVA_17)
                .handler("io.quarkus.amazon.lambda.runtime.QuarkusStreamHandler::handleRequest")
                .memorySize(2048)
                .timeout(Duration.seconds(60))
                .code(Code.fromAsset("../backend/target/function.zip"))
                .environment(names.getLambdaEnvironment("As2S3EventLambda"))
                .snapStart(SnapStartConf.ON_PUBLISHED_VERSIONS)
                .build();

        Objects.requireNonNull(quarkusLambda.getRole()).addManagedPolicy(ManagedPolicy.fromAwsManagedPolicyName("AmazonDynamoDBFullAccess"));
        Objects.requireNonNull(quarkusLambda.getRole()).addManagedPolicy(ManagedPolicy.fromAwsManagedPolicyName("CloudWatchFullAccess"));
        Objects.requireNonNull(quarkusLambda.getRole()).addManagedPolicy(ManagedPolicy.fromAwsManagedPolicyName("AmazonS3FullAccess"));
        Objects.requireNonNull(quarkusLambda.getRole()).addManagedPolicy(ManagedPolicy.fromAwsManagedPolicyName("AmazonSQSFullAccess"));

        s3Bucket.grantRead(quarkusLambda);

        s3Bucket.addEventNotification(EventType.OBJECT_CREATED_PUT, new LambdaDestination(quarkusLambda));

        CfnOutput.Builder.create(this, "S3BucketNameForSending")
                .description("This is the bucket to put edi file")
                .value(s3Bucket.getBucketName())
                .exportName("EdiSendS3Bucket" + names.exportSuffix)
                .build();

        CfnOutput.Builder.create(this, "S3BucketNameForReceiving")
                .description("This is the bucket to receive edi file")
                .value(s3ReceiveBucket.getBucketName())
                .exportName("EdiReceiveS3Bucket" + names.exportSuffix)
                .build();

        CfnOutput.Builder.create(this, "LambdaFunctionName")
                .description("This is the lambda function name")
                .value(quarkusLambda.getFunctionName())
                .exportName("S3EventLambdaFunction" + names.exportSuffix)
                .build();

    }

}
