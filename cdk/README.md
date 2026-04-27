# Serverless AS2 CDK Infrastructure

AWS CDK infrastructure for deploying the Serverless AS2 application.

## Architecture

- **Frontend**: Vue application deployed to S3 with CloudFront
- **API**: AWS API Gateway routes requests to Lambda functions
- **Data Storage**: DynamoDB tables for AS2 configuration and logs
- **Authentication**: AWS Cognito for user management
- **Asynchronous Jobs**: SQS integrated with Lambda for background processing

## Resource Naming

All resource names are centralized in `ResourceNames.java` and follow a consistent pattern:

```
as2-{type}-{name}-{env}-{region}[-{account}]
```

| Resource Type | Example Name |
|--------------|--------------|
| S3 Buckets | `as2-send-bucket-dev-us-east-1-123456789012` |
| SQS Queue | `as2-sqs-queue-dev-us-east-1` |
| DynamoDB Tables | `as2-table-partner-dev-us-east-1` |
| API Gateway | `as2-manage-api-dev-us-east-1` |
| Cognito | `as2-cognito-user-pool-dev-us-east-1` |
| Lambda Functions | `as2-lambda-manage-dev-us-east-1` |

## Prerequisites

- AWS CLI configured with appropriate permissions
- Java 17+
- Maven 3.6+
- Node.js 18+
- AWS CDK CLI (`npm install -g aws-cdk`)

## CDK Context Parameters

| Parameter | Description | Required |
|-----------|-------------|----------|
| `account` | AWS Account ID | Yes |
| `region` | AWS Region | Yes |
| `env` | Environment (dev, staging, prod) | Yes |
| `domain` | AS2 Receiver domain URL | No |

## Deployment

### Quick Start

Use the deploy script from the project root:

```bash
# Auto-detect account/region (in AWS CloudShell)
./deploy.sh -y

# Specify parameters
./deploy.sh -a 123456789012 -r us-east-1 -e dev
```

### Manual Deployment

1. Build the backend:
   ```bash
   cd backend
   mvn clean package -DskipTests=true
   ```

2. Deploy CDK stacks:
   ```bash
   cd cdk
   
   # Bootstrap CDK (first time only)
   cdk bootstrap aws://ACCOUNT/REGION
   
   # Deploy all stacks
   cdk deploy --all --context account=ACCOUNT --context region=REGION --context env=ENV
   ```

### Stack Deployment Order

1. `S3EventLambdaStack` - S3 buckets and S3 event Lambda
2. `SQSLambdaStack` - SQS queue and SQS event Lambda
3. `AS2ReceiverLambdaStack` - AS2 Receiver API and Lambda
4. `ManageLambdaStack` - Management API, Cognito, DynamoDB tables
5. `FrontendDeploymentStack` - Frontend S3 bucket and CloudFront

## Stacks

| Stack | Resources |
|-------|-----------|
| `S3EventLambdaStack` | Send/Receive S3 buckets, S3 event Lambda |
| `SQSLambdaStack` | SQS queue, SQS event Lambda |
| `AS2ReceiverLambdaStack` | AS2 Receiver API Gateway, Receiver Lambda |
| `ManageLambdaStack` | Management API, Cognito, DynamoDB tables, Management Lambda |
| `FrontendDeploymentStack` | Frontend S3 bucket, CloudFront distribution |

## Cleanup

Remove all resources:

```bash
cdk destroy --all --context account=ACCOUNT --context region=REGION --context env=ENV
```

## License

GPL-3.0 License
