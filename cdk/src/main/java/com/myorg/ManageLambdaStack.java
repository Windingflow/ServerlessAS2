package com.myorg;

import software.amazon.awscdk.CfnOutput;
import software.amazon.awscdk.Duration;
import software.amazon.awscdk.Stack;
import software.amazon.awscdk.StackProps;
import software.amazon.awscdk.services.apigateway.*;
import software.amazon.awscdk.services.cognito.*;
import software.amazon.awscdk.services.dynamodb.AttributeType;
import software.amazon.awscdk.services.dynamodb.BillingMode;
import software.amazon.awscdk.services.dynamodb.StreamViewType;
import software.amazon.awscdk.services.dynamodb.Table;
import software.amazon.awscdk.services.iam.ManagedPolicy;
import software.amazon.awscdk.services.lambda.Code;
import software.amazon.awscdk.services.lambda.Function;
import software.amazon.awscdk.services.lambda.Runtime;
import software.amazon.awscdk.services.lambda.SnapStartConf;
import software.constructs.Construct;

import java.util.List;
import java.util.Objects;

public class ManageLambdaStack extends Stack {

    private String backendUrl;

    private String cognitoUserPoolId;

    private String cognitoUserPoolClientId;

    public ManageLambdaStack(final Construct scope, final String id) {
        this(scope, id, null);
    }

    public ManageLambdaStack(final Construct scope, final String id, final StackProps props) {
        super(scope, id, props);

        ResourceNames names = new ResourceNames(this);

        // define cognito user pool
        CfnUserPool cfnUserPool = CfnUserPool.Builder.create(this, "MyUserPool")
                .userPoolName(names.cognitoUserPool)
                .mfaConfiguration("OFF")
                .autoVerifiedAttributes(List.of("email"))
                .emailVerificationSubject("Verify your email for MyApp!")
                .emailVerificationMessage("Dear user, please verify your email address by entering this verification code: {####}. This code will expire in 24 hours.")
                .policies(CfnUserPool.PoliciesProperty.builder()
                        .passwordPolicy(CfnUserPool.PasswordPolicyProperty.builder()
                                .minimumLength(8)
                                .requireLowercase(false)
                                .requireNumbers(false)
                                .requireSymbols(false)
                                .requireUppercase(false)
                                .temporaryPasswordValidityDays(7).build()).build())
                .schema(List.of(CfnUserPool.SchemaAttributeProperty.builder()
                        .name("email").attributeDataType("String").required(true).mutable(true).build()))
                .build();
        // define coginito user pool client
        CfnUserPoolClient cfnUserPoolClient = CfnUserPoolClient.Builder.create(this, "MyUserPoolClient")
                .userPoolId(cfnUserPool.getAttrUserPoolId())
                .clientName(names.cognitoUserPoolClient)
                .generateSecret(false)
                .explicitAuthFlows(List.of("ADMIN_NO_SRP_AUTH", "USER_PASSWORD_AUTH"))
                .build();

        CognitoUserPoolsAuthorizer authorizer = CognitoUserPoolsAuthorizer.Builder.create(this, "MyUserPoolAuthorizer")
                .authorizerName(names.cognitoAuthorizer)
                .cognitoUserPools(List.of(UserPool.fromUserPoolId(this, "ImportedUserPool", cfnUserPool.getRef())))
                .build();

        // define api gateway
        RestApi manageApi = RestApi.Builder.create(this, "ManageAPI")
                .restApiName(names.manageApi)
                .deployOptions(StageOptions.builder().stageName(names.getEnv()).build())
                .defaultCorsPreflightOptions(CorsOptions.builder()
                        .allowHeaders(List.of(
                                "Content-Type",
                                "Authorization",
                                "X-Amz-Date",
                                "X-Amz-Security-Token",
                                "X-Api-Key",
                                "AS2-Version",
                                "AS2-From",
                                "AS2-To",
                                "Content-Disposition",
                                "Content-Transfer-Encoding",
                                "Disposition-Notification-To",
                                "Disposition-Notification-Options",
                                "File-Name",
                                "Message-ID",
                                "Date",
                                "*"
                        ))
                        .allowMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"))
                        .allowOrigins(List.of("*"))
                        .maxAge(Duration.seconds(86400))
                        .build())
                .build();

        // Define Dynamodb Resources-AS2
        Table as2Table = Table.Builder.create(this, "As2Table")
                .tableName(names.tableAs2)
                .partitionKey(software.amazon.awscdk.services.dynamodb.Attribute.builder()
                        .name("tenantId")
                        .type(software.amazon.awscdk.services.dynamodb.AttributeType.STRING)
                        .build())
                .sortKey(software.amazon.awscdk.services.dynamodb.Attribute.builder()
                        .name("as2Id")
                        .type(software.amazon.awscdk.services.dynamodb.AttributeType.STRING)
                        .build())
                .billingMode(BillingMode.PAY_PER_REQUEST)
                .stream(StreamViewType.NEW_IMAGE)
                .build();

        // Define the global secondary index for the table
        as2Table.addGlobalSecondaryIndex(software.amazon.awscdk.services.dynamodb.GlobalSecondaryIndexProps.builder()
                .indexName("appIdAndMyAs2Id")
                .partitionKey(software.amazon.awscdk.services.dynamodb.Attribute.builder().name("appId").type(software.amazon.awscdk.services.dynamodb.AttributeType.STRING).build())
                .sortKey(software.amazon.awscdk.services.dynamodb.Attribute.builder().name("as2Id").type(software.amazon.awscdk.services.dynamodb.AttributeType.STRING).build())
                .projectionType(software.amazon.awscdk.services.dynamodb.ProjectionType.ALL)
                .build());

        // Define Dynamodb Resources-Partner
        Table partnerTable = Table.Builder.create(this, "PartnerTable")
                .tableName(names.tablePartner)
                .partitionKey(software.amazon.awscdk.services.dynamodb.Attribute.builder()
                        .name("tenantId")
                        .type(software.amazon.awscdk.services.dynamodb.AttributeType.STRING)
                        .build())
                .sortKey(software.amazon.awscdk.services.dynamodb.Attribute.builder()
                        .name("as2Id")
                        .type(software.amazon.awscdk.services.dynamodb.AttributeType.STRING)
                        .build())
                .billingMode(BillingMode.PAY_PER_REQUEST)
                .stream(StreamViewType.NEW_IMAGE)
                .build();

        // Define the global secondary index for the table
        partnerTable.addGlobalSecondaryIndex(software.amazon.awscdk.services.dynamodb.GlobalSecondaryIndexProps.builder()
                .indexName("appIdAndMyAs2Id")
                .partitionKey(software.amazon.awscdk.services.dynamodb.Attribute.builder().name("appId").type(software.amazon.awscdk.services.dynamodb.AttributeType.STRING).build())
                .sortKey(software.amazon.awscdk.services.dynamodb.Attribute.builder().name("as2Id").type(software.amazon.awscdk.services.dynamodb.AttributeType.STRING).build())
                .projectionType(software.amazon.awscdk.services.dynamodb.ProjectionType.ALL)
                .build());

        // Define Dynamodb Resources-Cert
        Table certTable = Table.Builder.create(this, "CertTable")
                .tableName(names.tableCert)
                .partitionKey(software.amazon.awscdk.services.dynamodb.Attribute.builder()
                        .name("myAs2Id")
                        .type(software.amazon.awscdk.services.dynamodb.AttributeType.STRING)
                        .build())
                .sortKey(software.amazon.awscdk.services.dynamodb.Attribute.builder()
                        .name("partnerAs2Id")
                        .type(software.amazon.awscdk.services.dynamodb.AttributeType.STRING)
                        .build())
                .billingMode(BillingMode.PAY_PER_REQUEST)
                .stream(StreamViewType.NEW_IMAGE)
                .build();

        // Define the global secondary index for the table
        certTable.addGlobalSecondaryIndex(software.amazon.awscdk.services.dynamodb.GlobalSecondaryIndexProps.builder()
                .indexName("appIdAndMyAs2Id")
                .partitionKey(software.amazon.awscdk.services.dynamodb.Attribute.builder().name("appId").type(software.amazon.awscdk.services.dynamodb.AttributeType.STRING).build())
                .sortKey(software.amazon.awscdk.services.dynamodb.Attribute.builder().name("myAs2Id").type(software.amazon.awscdk.services.dynamodb.AttributeType.STRING).build())
                .projectionType(software.amazon.awscdk.services.dynamodb.ProjectionType.ALL)
                .build()
        );

        // Define Dynamodb Resources-Partnership
        Table partnershipTable = Table.Builder.create(this, "PartnershipTable")
                .tableName(names.tablePartnership)
                .partitionKey(software.amazon.awscdk.services.dynamodb.Attribute.builder()
                        .name("myAs2Id")
                        .type(software.amazon.awscdk.services.dynamodb.AttributeType.STRING)
                        .build())
                .sortKey(software.amazon.awscdk.services.dynamodb.Attribute.builder()
                        .name("partnerAs2Id")
                        .type(software.amazon.awscdk.services.dynamodb.AttributeType.STRING)
                        .build())
                .billingMode(BillingMode.PAY_PER_REQUEST)
                .stream(StreamViewType.NEW_IMAGE)
                .build();

        // Define the global secondary index for the table
        partnershipTable.addGlobalSecondaryIndex(software.amazon.awscdk.services.dynamodb.GlobalSecondaryIndexProps.builder()
                .indexName("appIdAndMyAs2Id")
                .partitionKey(software.amazon.awscdk.services.dynamodb.Attribute.builder().name("appId").type(software.amazon.awscdk.services.dynamodb.AttributeType.STRING).build())
                .sortKey(software.amazon.awscdk.services.dynamodb.Attribute.builder().name("myAs2Id").type(software.amazon.awscdk.services.dynamodb.AttributeType.STRING).build())
                .projectionType(software.amazon.awscdk.services.dynamodb.ProjectionType.ALL)
                .build()
        );

        partnershipTable.addGlobalSecondaryIndex(software.amazon.awscdk.services.dynamodb.GlobalSecondaryIndexProps.builder()
                .indexName("myAs2IdAndTenantId")
                .partitionKey(software.amazon.awscdk.services.dynamodb.Attribute.builder().name("myAs2Id").type(software.amazon.awscdk.services.dynamodb.AttributeType.STRING).build())
                .sortKey(software.amazon.awscdk.services.dynamodb.Attribute.builder().name("tenantId").type(software.amazon.awscdk.services.dynamodb.AttributeType.STRING).build())
                .projectionType(software.amazon.awscdk.services.dynamodb.ProjectionType.ALL)
                .build()
        );

        partnershipTable.addGlobalSecondaryIndex(software.amazon.awscdk.services.dynamodb.GlobalSecondaryIndexProps.builder()
                .indexName("partnerAs2IdAndTenantId")
                .partitionKey(software.amazon.awscdk.services.dynamodb.Attribute.builder().name("partnerAs2Id").type(software.amazon.awscdk.services.dynamodb.AttributeType.STRING).build())
                .sortKey(software.amazon.awscdk.services.dynamodb.Attribute.builder().name("tenantId").type(software.amazon.awscdk.services.dynamodb.AttributeType.STRING).build())
                .projectionType(software.amazon.awscdk.services.dynamodb.ProjectionType.ALL)
                .build()
        );

        // Define Dynamodb Resources-TrackLog
        Table trackLogTable = Table.Builder.create(this, "TrackLogTable")
                .tableName(names.tableTrackLog)
                .partitionKey(software.amazon.awscdk.services.dynamodb.Attribute.builder()
                        .name("id")
                        .type(software.amazon.awscdk.services.dynamodb.AttributeType.STRING)
                        .build())
                .billingMode(BillingMode.PAY_PER_REQUEST)
                .stream(StreamViewType.NEW_IMAGE)
                .build();

        trackLogTable.addGlobalSecondaryIndex(software.amazon.awscdk.services.dynamodb.GlobalSecondaryIndexProps.builder()
                .indexName("appIdAndMyAs2IdAndGmtCreate")
                .partitionKey(software.amazon.awscdk.services.dynamodb.Attribute.builder().name("appIdAndMyAs2Id").type(software.amazon.awscdk.services.dynamodb.AttributeType.STRING).build())
                .sortKey(software.amazon.awscdk.services.dynamodb.Attribute.builder().name("gmtCreate").type(AttributeType.NUMBER).build())
                .projectionType(software.amazon.awscdk.services.dynamodb.ProjectionType.ALL)
                .build()
        );

        trackLogTable.addGlobalSecondaryIndex(software.amazon.awscdk.services.dynamodb.GlobalSecondaryIndexProps.builder()
                .indexName("bucketNameAndEdiUrl")
                .partitionKey(software.amazon.awscdk.services.dynamodb.Attribute.builder().name("bucketName").type(software.amazon.awscdk.services.dynamodb.AttributeType.STRING).build())
                .sortKey(software.amazon.awscdk.services.dynamodb.Attribute.builder().name("ediUrl").type(software.amazon.awscdk.services.dynamodb.AttributeType.STRING).build())
                .projectionType(software.amazon.awscdk.services.dynamodb.ProjectionType.ALL)
                .build()
        );

        trackLogTable.addGlobalSecondaryIndex(software.amazon.awscdk.services.dynamodb.GlobalSecondaryIndexProps.builder()
                .indexName("appIdAndStatusAndGmtCreate")
                .partitionKey(software.amazon.awscdk.services.dynamodb.Attribute.builder().name("appIdAndStatus").type(software.amazon.awscdk.services.dynamodb.AttributeType.STRING).build())
                .sortKey(software.amazon.awscdk.services.dynamodb.Attribute.builder().name("gmtCreate").type(AttributeType.NUMBER).build())
                .projectionType(software.amazon.awscdk.services.dynamodb.ProjectionType.ALL)
                .build()
        );

        trackLogTable.addGlobalSecondaryIndex(software.amazon.awscdk.services.dynamodb.GlobalSecondaryIndexProps.builder()
                .indexName("appIdAndGmtCreate")
                .partitionKey(software.amazon.awscdk.services.dynamodb.Attribute.builder().name("appId").type(software.amazon.awscdk.services.dynamodb.AttributeType.STRING).build())
                .sortKey(software.amazon.awscdk.services.dynamodb.Attribute.builder().name("gmtCreate").type(AttributeType.NUMBER).build())
                .projectionType(software.amazon.awscdk.services.dynamodb.ProjectionType.ALL)
                .build()
        );

        // Define the Lambda function with the Quarkus package (JAR or native binary)
        Function quarkusLambda = Function.Builder.create(this, "As2ManageLambda")
                .functionName(names.lambdaManage)
                .runtime(Runtime.JAVA_17)
                .handler("io.quarkus.amazon.lambda.runtime.QuarkusStreamHandler::handleRequest")
                .memorySize(2048)
                .timeout(Duration.seconds(60))
                .code(Code.fromAsset("../backend/target/function.zip"))
                .environment(names.getLambdaEnvironment("As2ManageLambda"))
                .snapStart(SnapStartConf.ON_PUBLISHED_VERSIONS)
                .build();



        // add policy to the lambda function for execution
        Objects.requireNonNull(quarkusLambda.getRole()).addManagedPolicy(ManagedPolicy.fromAwsManagedPolicyName("AmazonDynamoDBFullAccess"));
        Objects.requireNonNull(quarkusLambda.getRole()).addManagedPolicy(ManagedPolicy.fromAwsManagedPolicyName("CloudWatchFullAccess"));
        Objects.requireNonNull(quarkusLambda.getRole()).addManagedPolicy(ManagedPolicy.fromAwsManagedPolicyName("AmazonS3FullAccess"));
        Objects.requireNonNull(quarkusLambda.getRole()).addManagedPolicy(ManagedPolicy.fromAwsManagedPolicyName("AmazonSQSFullAccess"));



        // Use proxy integration to reduce the number of permissions
        LambdaIntegration lambdaIntegration = LambdaIntegration.Builder.create(quarkusLambda)
                .proxy(true)
                .build();

        // Create a single proxy resource that handles all requests
        Resource proxyResource = manageApi.getRoot().addResource("{proxy+}");
        proxyResource.addMethod("ANY", lambdaIntegration, MethodOptions.builder()
                .authorizer(authorizer)
                .authorizationType(AuthorizationType.COGNITO)
                .build());

        // Add a root method to handle requests to the root path
        manageApi.getRoot().addMethod("ANY", lambdaIntegration, MethodOptions.builder()
                .authorizer(authorizer)
                .authorizationType(AuthorizationType.COGNITO)
                .build());

        // Output the resources that created for the API
        CfnOutput output = CfnOutput.Builder.create(this, "ManageAPIOutput")
                .value(manageApi.getUrl())
                .description("The URL of the API Gateway")
                .exportName("ApiGatewayUrl" + names.exportSuffix)
                .build();

        CfnOutput.Builder.create(this, "CognitoUserPoolIdOutput")
                .value(cfnUserPool.getAttrUserPoolId())
                .description("The ID of the Cognito User Pool")
                .exportName("CognitoUserPoolId" + names.exportSuffix)
                .build();

        CfnOutput.Builder.create(this, "CognitoUserPoolClientIdOutput")
                .value(cfnUserPoolClient.getAttrClientId())
                .description("The Client ID of the Cognito User Pool")
                .exportName("CognitoUserPoolClientId" + names.exportSuffix)
                .build();

        CfnOutput.Builder.create(this, "As2TableOutput")
                .value(as2Table.getTableName())
                .description("The name of the DynamoDB table-as2")
                .build();

        CfnOutput.Builder.create(this, "CertTableOutput")
                .value(certTable.getTableName())
                .description("The name of the DynamoDB table-cert")
                .build();

        CfnOutput.Builder.create(this, "PartnerTableOutput")
                .value(partnerTable.getTableName())
                .description("The name of the DynamoDB table-partner")
                .build();

        CfnOutput.Builder.create(this, "PartnershipTableOutput")
                .value(partnershipTable.getTableName())
                .description("The name of the DynamoDB table-partnership")
                .build();

        CfnOutput.Builder.create(this, "TrackLogTableOutput")
                .value(trackLogTable.getTableName())
                .description("The name of the DynamoDB table-trackLog")
                .build();

        // Output AS2Sender specific resources
        CfnOutput.Builder.create(this, "As2SenderApiUrl")
                .description("API Gateway URL for AS2 Sender")
                .value(manageApi.getUrl() + "send/file")
                .exportName("As2SenderApiUrl" + names.exportSuffix)
                .build();


        this.backendUrl = output.getValue().toString();
        this.cognitoUserPoolId = cfnUserPool.getAttrUserPoolId();
        this.cognitoUserPoolClientId = cfnUserPoolClient.getAttrClientId();
    }

    public String getBackendUrl() {
        return this.backendUrl;
    }

    public String getCognitoUserPoolId() {
        return this.cognitoUserPoolId;
    }

    public String getCognitoClientId() {
        return this.cognitoUserPoolClientId;
    }

}
