package com.myorg;

import software.amazon.awscdk.CfnOutput;
import software.amazon.awscdk.Duration;
import software.amazon.awscdk.Stack;
import software.amazon.awscdk.StackProps;
import software.amazon.awscdk.services.apigateway.*;
import software.amazon.awscdk.services.iam.ManagedPolicy;
import software.amazon.awscdk.services.lambda.Code;
import software.amazon.awscdk.services.lambda.Function;
import software.amazon.awscdk.services.lambda.Runtime;
import software.amazon.awscdk.services.lambda.SnapStartConf;
import software.constructs.Construct;

import java.util.Objects;

public class AS2ReceiverLambdaStack extends Stack {

    private Function receiverLambda;


    public AS2ReceiverLambdaStack(final Construct scope, final String id) {
        this(scope, id, null);
    }

    public AS2ReceiverLambdaStack(final Construct scope, final String id, final StackProps props) {
        super(scope, id, props);

        ResourceNames names = new ResourceNames(this);

        // Create API Gateway for AS2 Receiver
        RestApi receiverApi = RestApi.Builder.create(this, "AS2ReceiverAPI")
                .restApiName(names.receiverApi)
                .deployOptions(StageOptions.builder().stageName(names.getEnv()).build())
                .defaultCorsPreflightOptions(CorsOptions.builder()
                        .allowHeaders(java.util.List.of("Content-Type", "Authorization", "X-Amz-Date", "X-Amz-Security-Token", "X-Api-Key",
                                "AS2-From", "AS2-To", "Content-Disposition", "Content-Transfer-Encoding", "Content-Description",
                                "Disposition-Notification-To", "Disposition-Notification-Options", "Message-ID"))
                        .allowMethods(java.util.List.of("POST", "OPTIONS"))
                        .allowOrigins(java.util.List.of("*"))
                        .build())
                .binaryMediaTypes(java.util.List.of("*/*"))
                .build();

        // Define the AS2 Receiver Lambda function
        receiverLambda = Function.Builder.create(this, "As2ReceiverLambda")
                .functionName(names.lambdaReceiver)
                .runtime(Runtime.JAVA_17)
                .handler("io.quarkus.amazon.lambda.runtime.QuarkusStreamHandler::handleRequest")
                .memorySize(2048)
                .timeout(Duration.seconds(30))
                .code(Code.fromAsset("../backend/target/function.zip"))
                .environment(names.getReceiverLambdaEnvironment("As2ReceiverLambda"))
                .snapStart(SnapStartConf.ON_PUBLISHED_VERSIONS)
                .build();

        // Add necessary IAM policies to the Lambda function
        Objects.requireNonNull(receiverLambda.getRole()).addManagedPolicy(ManagedPolicy.fromAwsManagedPolicyName("AmazonDynamoDBFullAccess"));
        Objects.requireNonNull(receiverLambda.getRole()).addManagedPolicy(ManagedPolicy.fromAwsManagedPolicyName("CloudWatchFullAccess"));
        Objects.requireNonNull(receiverLambda.getRole()).addManagedPolicy(ManagedPolicy.fromAwsManagedPolicyName("AmazonS3FullAccess"));
        Objects.requireNonNull(receiverLambda.getRole()).addManagedPolicy(ManagedPolicy.fromAwsManagedPolicyName("AmazonSQSFullAccess"));

        // Create Lambda integration
        LambdaIntegration lambdaIntegration = LambdaIntegration.Builder.create(receiverLambda)
                .proxy(true)
                .build();

        // Create /receive endpoint for AS2 message reception
        Resource receiveResource = receiverApi.getRoot().addResource("receive");
        receiveResource.addMethod("POST", lambdaIntegration, MethodOptions.builder()
                .build());

        // Output the API Gateway URL
        CfnOutput.Builder.create(this, "AS2ReceiverApiUrl")
                .description("API Gateway endpoint URL for AS2 Receiver function")
                .value(receiverApi.getUrl() + "receive/")
                .exportName("AS2ReceiverApiUrl" + names.exportSuffix)
                .build();

        // Output the Lambda ARN
        CfnOutput.Builder.create(this, "AS2ReceiverLambdaArn")
                .description("AS2 Receiver Lambda Function ARN")
                .value(receiverLambda.getFunctionArn())
                .exportName("AS2ReceiverLambdaArn" + names.exportSuffix)
                .build();
    }


}
