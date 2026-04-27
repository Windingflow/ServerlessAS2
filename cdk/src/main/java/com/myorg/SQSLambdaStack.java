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
import software.amazon.awscdk.services.sqs.Queue;
import software.constructs.Construct;

import java.util.Objects;

public class SQSLambdaStack extends Stack {

    public SQSLambdaStack(final Construct scope, final String id) {
        this(scope, id, null);
    }

    public SQSLambdaStack(final Construct scope, final String id, final StackProps props) {
        super(scope, id, props);

        ResourceNames names = new ResourceNames(this);

        // define sqs resource
        Queue queue = Queue.Builder.create(this, "SQSLambdaQueue")
                .queueName(names.sqsQueue)
                .retentionPeriod(Duration.days(14))
                .build();

        // Define the Lambda function with the Quarkus package (JAR or native binary)
        Function quarkusLambda = Function.Builder.create(this, "As2SqsEventLambda")
                .functionName(names.lambdaSqsEvent)
                .runtime(Runtime.JAVA_17)
                .handler("io.quarkus.amazon.lambda.runtime.QuarkusStreamHandler::handleRequest")
                .memorySize(2048)
                .timeout(Duration.seconds(60))
                .code(Code.fromAsset("../backend/target/function.zip"))
                .environment(names.getLambdaEnvironment("As2SqsEventLambda"))
                .snapStart(SnapStartConf.ON_PUBLISHED_VERSIONS)
                .build();

        Objects.requireNonNull(quarkusLambda.getRole()).addManagedPolicy(ManagedPolicy.fromAwsManagedPolicyName("AmazonDynamoDBFullAccess"));
        Objects.requireNonNull(quarkusLambda.getRole()).addManagedPolicy(ManagedPolicy.fromAwsManagedPolicyName("CloudWatchFullAccess"));
        Objects.requireNonNull(quarkusLambda.getRole()).addManagedPolicy(ManagedPolicy.fromAwsManagedPolicyName("AmazonS3FullAccess"));
        Objects.requireNonNull(quarkusLambda.getRole()).addManagedPolicy(ManagedPolicy.fromAwsManagedPolicyName("AmazonSQSFullAccess"));

        queue.grantConsumeMessages(quarkusLambda);

        CfnOutput.Builder.create(this, "SQSQueue")
                .description("This is the queue to receive the message")
                .value(queue.getQueueName())
                .exportName("SQSQueue" + names.exportSuffix)
                .build();


        CfnOutput.Builder.create(this, "LambdaFunctionName")
                .description("This is the lambda function name")
                .value(quarkusLambda.getFunctionName())
                .exportName("SQSEventLambda" + names.exportSuffix)
                .build();

    }

}
