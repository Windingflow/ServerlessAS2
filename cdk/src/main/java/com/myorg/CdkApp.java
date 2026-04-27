package com.myorg;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awscdk.App;
import software.amazon.awscdk.Environment;
import software.amazon.awscdk.StackProps;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.awscore.exception.AwsServiceException;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.cloudformation.CloudFormationClient;
import software.amazon.awssdk.services.cloudformation.model.*;

import java.util.HashMap;
import java.util.Map;

public class CdkApp {
    private static final Logger log = LoggerFactory.getLogger(CdkApp.class);

    public static void main(final String[] args) throws AwsServiceException {
        App app = new App();

        //new CdkStack(app, "CdkStack", StackProps.builder()
        // If you don't specify 'env', this stack will be environment-agnostic.
        // Account/Region-dependent features and context lookups will not work,
        // but a single synthesized template can be deployed anywhere.

        // Uncomment the next block to specialize this stack for the AWS Account
        // and Region that are implied by the current CLI configuration.
                /*
                .env(Environment.builder()
                        .account(System.getenv("CDK_DEFAULT_ACCOUNT"))
                        .region(System.getenv("CDK_DEFAULT_REGION"))
                        .build())
                */

        // Uncomment the next block if you know exactly what Account and Region you
        // want to deploy the stack to.
                /*
                .env(Environment.builder()
                        .account("123456789012")
                        .region("us-east-1")
                        .build())
                */

        // For more information, see https://docs.aws.amazon.com/cdk/latest/guide/environments.html
        //.build());
        
        String account = (String) app.getNode().tryGetContext("account");
        String region = (String) app.getNode().tryGetContext("region");
        String env = (String) app.getNode().tryGetContext("env");

        // Add env + region suffix to stack names for multi-instance deployment support
        String stackSuffix = "-" + env + "-" + region;

        S3EventLambdaStack s3EventLambdaStack = new S3EventLambdaStack(app, "S3EventLambdaStack" + stackSuffix, StackProps.builder()
                .env(Environment.builder().account(account).region(region).build())
                .build());

        SQSLambdaStack sqsLambdaStack = new SQSLambdaStack(app, "SQSLambdaStack" + stackSuffix, StackProps.builder()
                .env(Environment.builder().account(account).region(region).build())
                .build());

        AS2ReceiverLambdaStack as2ReceiverLambdaStack = new AS2ReceiverLambdaStack(app, "AS2ReceiverLambdaStack" + stackSuffix, StackProps.builder()
                .env(Environment.builder().account(account).region(region).build())
                .build());

        DefaultCredentialsProvider provider = DefaultCredentialsProvider.create();

        ManageLambdaStack manageLambdaStack = new ManageLambdaStack(app, "ManageLambdaStack" + stackSuffix, StackProps.builder()
                .env(Environment.builder().account(account).region(region).build())
                .build());

        manageLambdaStack.addDependency(s3EventLambdaStack);
        manageLambdaStack.addDependency(sqsLambdaStack);
        manageLambdaStack.addDependency(as2ReceiverLambdaStack);

        // Set the profile explicitly (optional)
        System.setProperty("aws.profile", "default");

        // Create a CloudFormation client
        CloudFormationClient cfClient = CloudFormationClient.builder()
                .region(Region.of(region))
                .credentialsProvider(provider)
                .build();

        Map<String, String> parameters = new HashMap<>();
        parameters.put("VITE_REGION", region);

        // Check if ManageLambdaStack and AS2ReceiverLambdaStack exist and get their outputs
        boolean manageLambdaStackExists = false;
        String manageLambdaStackName = "ManageLambdaStack" + stackSuffix;
        try {
            DescribeStacksResponse response = cfClient.describeStacks(DescribeStacksRequest.builder()
                    .stackName(manageLambdaStackName)
                    .build());

            // If we reach here, the stack exists
            manageLambdaStackExists = true;
            log.info("{} found, retrieving outputs...", manageLambdaStackName);

            response.stacks().forEach(stack -> {
                stack.outputs().forEach(output -> {
                    if ("ManageAPIOutput".equals(output.outputKey())) {
                        log.info("API URL: {}", output.outputValue());
                        parameters.put("VITE_SERVER_URL", output.outputValue().replace("/Prod/", ""));
                    } else if ("CognitoUserPoolClientIdOutput".equals(output.outputKey())) {
                        log.info("Cognito Client ID: {}", output.outputValue());
                        parameters.put("VITE_CLIENT_ID", output.outputValue());
                    } else if ("CognitoUserPoolIdOutput".equals(output.outputKey())) {
                        log.info("Cognito User Pool ID: {}", output.outputValue());
                        parameters.put("VITE_USER_POOL_ID", output.outputValue());
                    }
                });
            });
        } catch (CloudFormationException e) {
            if (e.getMessage().contains("does not exist")) {
                log.info("{} does not exist yet, will be created during deployment", manageLambdaStackName);
                manageLambdaStackExists = false;
            } else {
                log.error("Error checking {} status", manageLambdaStackName, e);
                throw new RuntimeException("Failed to check backend stack status", e);
            }
        }

        // Check AS2ReceiverLambdaStack
        String as2ReceiverStackName = "AS2ReceiverLambdaStack" + stackSuffix;
        try {
            DescribeStacksResponse receiverResponse = cfClient.describeStacks(DescribeStacksRequest.builder()
                    .stackName(as2ReceiverStackName)
                    .build());

            // If we reach here, the stack exists
            log.info("{} found, retrieving outputs...", as2ReceiverStackName);

            receiverResponse.stacks().forEach(stack -> {
                stack.outputs().forEach(output -> {
                    if ("AS2ReceiverApiUrl".equals(output.outputKey())) {
                        log.info("AS2 Receiver API URL: {}", output.outputValue());
                        parameters.put("VITE_AS2_RECEIVER_URL", output.outputValue());
                    }
                });
            });
        } catch (CloudFormationException e) {
            if (e.getMessage().contains("does not exist")) {
                log.info("{} does not exist yet, will be created during deployment", as2ReceiverStackName);
            } else {
                log.error("Error checking {} status", as2ReceiverStackName, e);
                // Don't fail here, just log the error
                log.warn("Failed to check {} status, continuing without AS2 receiver URL", as2ReceiverStackName);
            }
        }

        cfClient.close();

        log.info("Parameters is {}", parameters);

        // Only create FrontendDeploymentStack if ManageLambdaStack exists and we have the required parameters
        if (manageLambdaStackExists && parameters.containsKey("VITE_SERVER_URL") && parameters.containsKey("VITE_CLIENT_ID")) {
            FrontendDeploymentStack frontendDeploymentStack = new FrontendDeploymentStack(app, "FrontendDeploymentStack" + stackSuffix, StackProps.builder()
                    .env(Environment.builder().account(account).region(region).build())
                    .build(), parameters);

            frontendDeploymentStack.addDependency(manageLambdaStack);
        } else {
            log.info("Skipping FrontendDeploymentStack{} creation - ManageLambdaStack{} must be deployed with complete outputs first", stackSuffix, stackSuffix);
        }

        app.synth();

    }
}

