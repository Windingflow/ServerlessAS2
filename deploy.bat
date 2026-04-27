@echo off
setlocal enabledelayedexpansion

rem Set default values
set "ENVIRONMENT=dev"
set "PROFILE=default"
set "ACCOUNT="
set "REGION="
set "RESOURCE_PREFIX=as2"
set "AUTO_APPROVE=0"
set "QUIET_MODE=0"

rem Parse command line arguments
:parse_args
if "%~1"=="" goto :validate_args
if "%~1"=="-a" (
    set "ACCOUNT=%~2"
    shift
    shift
    goto :parse_args
)
if "%~1"=="--account" (
    set "ACCOUNT=%~2"
    shift
    shift
    goto :parse_args
)
if "%~1"=="-r" (
    set "REGION=%~2"
    shift
    shift
    goto :parse_args
)
if "%~1"=="--region" (
    set "REGION=%~2"
    shift
    shift
    goto :parse_args
)
if "%~1"=="-e" (
    set "ENVIRONMENT=%~2"
    shift
    shift
    goto :parse_args
)
if "%~1"=="--environment" (
    set "ENVIRONMENT=%~2"
    shift
    shift
    goto :parse_args
)
if "%~1"=="-p" (
    set "PROFILE=%~2"
    shift
    shift
    goto :parse_args
)
if "%~1"=="--profile" (
    set "PROFILE=%~2"
    shift
    shift
    goto :parse_args
)
if "%~1"=="--prefix" (
    set "RESOURCE_PREFIX=%~2"
    shift
    shift
    goto :parse_args
)
if "%~1"=="-y" (
    set "AUTO_APPROVE=1"
    shift
    goto :parse_args
)
if "%~1"=="--yes" (
    set "AUTO_APPROVE=1"
    shift
    goto :parse_args
)
if "%~1"=="--auto-approve" (
    set "AUTO_APPROVE=1"
    shift
    goto :parse_args
)
if "%~1"=="-q" (
    set "QUIET_MODE=1"
    shift
    goto :parse_args
)
if "%~1"=="--quiet" (
    set "QUIET_MODE=1"
    shift
    goto :parse_args
)
if "%~1"=="-h" goto :usage
if "%~1"=="--help" goto :usage
echo Unknown option: %~1
goto :usage

:usage
echo Usage: %0 [OPTIONS]
echo.
echo Required parameters:
echo   -a, --account      AWS Account ID
echo   -r, --region       AWS Region
echo.
echo Optional parameters:
echo   -e, --environment  Environment (default: dev)
echo   -p, --profile      AWS Profile (default: default)
echo   --prefix           Resource name prefix (default: as2)
echo   -y, --yes          Auto-approve (skip confirmation prompts)
echo   -q, --quiet        Quiet mode (less verbose output)
echo   -h, --help         Show this help
echo.
echo Examples:
echo   %0 -a 123456789012 -r us-west-1
echo   %0 -a 123456789012 -r us-west-1 -y
echo   %0 -a 123456789012 -r us-west-1 -e staging -p my-profile
echo   %0 -a 123456789012 -r us-west-1 --prefix mycompany-as2
exit /b 1

:validate_args
if "%ACCOUNT%"=="" (
    echo [ERROR] Account is required
    goto :usage
)
if "%REGION%"=="" (
    echo [ERROR] Region is required
    goto :usage
)

echo === AS2 Application Deployment Script ===
echo Account: %ACCOUNT%
echo Region: %REGION%
echo Environment: %ENVIRONMENT%
echo Profile: %PROFILE%
echo Resource Prefix: %RESOURCE_PREFIX%
echo.

rem Confirmation prompt (unless auto-approve)
if "%AUTO_APPROVE%"=="0" (
    set /p "CONFIRM=Proceed with deployment? [Y/n]: "
    if /i "!CONFIRM!"=="n" (
        echo Deployment cancelled
        exit /b 0
    )
    if /i "!CONFIRM!"=="no" (
        echo Deployment cancelled
        exit /b 0
    )
)

rem Track deployment progress
set "TOTAL_STEPS=4"
set "CURRENT_STEP=0"

rem Check prerequisites
set /a CURRENT_STEP+=1
echo.
echo [%CURRENT_STEP%/%TOTAL_STEPS%] Checking prerequisites...

where aws >nul 2>&1
if errorlevel 1 (
    echo     [ERROR] AWS CLI is not installed or not in PATH
    exit /b 1
)

where cdk >nul 2>&1
if errorlevel 1 (
    echo     [ERROR] AWS CDK is not installed or not in PATH
    exit /b 1
)

where mvn >nul 2>&1
if errorlevel 1 (
    echo     [ERROR] Maven is not installed or not in PATH
    exit /b 1
)

where npm >nul 2>&1
if errorlevel 1 (
    echo     [ERROR] Node.js/npm is not installed or not in PATH
    exit /b 1
)

echo     [OK] All prerequisites installed

rem Set AWS profile
set "AWS_PROFILE=%PROFILE%"

rem Verify AWS credentials
echo [INFO] Verifying AWS credentials...
aws sts get-caller-identity --output text >nul 2>&1
if errorlevel 1 (
    echo     [ERROR] Failed to verify AWS credentials. Please configure AWS CLI with 'aws configure'
    exit /b 1
)

for /f "tokens=1" %%i in ('aws sts get-caller-identity --query Account --output text') do set "CURRENT_ACCOUNT=%%i"
echo     [OK] AWS credentials verified for account: %CURRENT_ACCOUNT%

rem Navigate to project root
set "PROJECT_ROOT=%~dp0"
if "%QUIET_MODE%"=="0" echo [INFO] Project root: %PROJECT_ROOT%

rem Generate date suffix for unique bucket names
for /f "tokens=1-3 delims=/" %%a in ('date /t') do (
    set "DATE_SUFFIX=%%c%%a%%b"
)
rem Fallback if date format is different
if "%DATE_SUFFIX%"=="" (
    for /f %%i in ('powershell -Command "Get-Date -Format yyyyMMdd"') do set "DATE_SUFFIX=%%i"
)

rem Generate base resource names
set "FRONTEND_BUCKET=%RESOURCE_PREFIX%-frontend-bucket-%DATE_SUFFIX%"
set "SEND_BUCKET=%RESOURCE_PREFIX%-send-bucket-%DATE_SUFFIX%"
set "RECEIVE_BUCKET=%RESOURCE_PREFIX%-receive-bucket-%DATE_SUFFIX%"
set "SQS_QUEUE=%RESOURCE_PREFIX%-sqs-queue-%DATE_SUFFIX%"

rem Display actual bucket names (with suffix for non-prod)
if "%ENVIRONMENT%"=="prod" (
    set "DISPLAY_FRONTEND_BUCKET=%FRONTEND_BUCKET%"
    set "DISPLAY_SEND_BUCKET=%SEND_BUCKET%"
    set "DISPLAY_RECEIVE_BUCKET=%RECEIVE_BUCKET%"
    set "DISPLAY_SQS_QUEUE=%SQS_QUEUE%"
) else (
    set "DISPLAY_FRONTEND_BUCKET=%FRONTEND_BUCKET%-%ENVIRONMENT%-%REGION%"
    set "DISPLAY_SEND_BUCKET=%SEND_BUCKET%-%ENVIRONMENT%-%REGION%"
    set "DISPLAY_RECEIVE_BUCKET=%RECEIVE_BUCKET%-%ENVIRONMENT%-%REGION%"
    set "DISPLAY_SQS_QUEUE=%SQS_QUEUE%-%ENVIRONMENT%-%REGION%"
)

rem Stack names with env + region suffix for multi-instance support
set "STACK_SUFFIX=-%ENVIRONMENT%-%REGION%"
set "S3_EVENT_STACK=S3EventLambdaStack%STACK_SUFFIX%"
set "SQS_STACK=SQSLambdaStack%STACK_SUFFIX%"
set "AS2_RECEIVER_STACK=AS2ReceiverLambdaStack%STACK_SUFFIX%"
set "MANAGE_STACK=ManageLambdaStack%STACK_SUFFIX%"
set "FRONTEND_STACK=FrontendDeploymentStack%STACK_SUFFIX%"

echo [INFO] Using resource names:
echo   Frontend Bucket: %DISPLAY_FRONTEND_BUCKET%
echo   Send Bucket: %DISPLAY_SEND_BUCKET%
echo   Receive Bucket: %DISPLAY_RECEIVE_BUCKET%
echo   SQS Queue: %DISPLAY_SQS_QUEUE%
echo.

rem Step 2: Build backend
set /a CURRENT_STEP+=1
echo.
echo [%CURRENT_STEP%/%TOTAL_STEPS%] Building backend...
cd /d "%PROJECT_ROOT%backend"

if "%QUIET_MODE%"=="1" (
    call mvn clean package -DskipTests=true -q
) else (
    call mvn clean package -DskipTests=true
)
if errorlevel 1 (
    echo     [ERROR] Backend build failed
    exit /b 1
)
echo     [OK] Backend JAR built

cd /d "%PROJECT_ROOT%"

rem Step 3: Deploy backend infrastructure
set /a CURRENT_STEP+=1
echo.
echo [%CURRENT_STEP%/%TOTAL_STEPS%] Deploying backend infrastructure...
cd /d "%PROJECT_ROOT%cdk"

if "%QUIET_MODE%"=="1" (
    call mvn compile -q
) else (
    call mvn compile
)
if errorlevel 1 (
    echo     [ERROR] CDK dependencies installation failed
    exit /b 1
)
echo     [OK] CDK dependencies installed

echo [INFO] Bootstrapping CDK...
call cdk bootstrap aws://%ACCOUNT%/%REGION% --profile %PROFILE% 2>nul
if errorlevel 1 (
    echo     [WARNING] CDK bootstrap may have failed, but continuing...
) else (
    echo     [OK] CDK bootstrapped
)

echo [INFO] Deploying S3 and SQS stacks...
call cdk deploy %S3_EVENT_STACK% %SQS_STACK% --require-approval never --profile %PROFILE% --context account=%ACCOUNT% --context region=%REGION% --context env=%ENVIRONMENT% --context frontendBucketName="%FRONTEND_BUCKET%" --context sendBucketName="%SEND_BUCKET%" --context receiveBucketName="%RECEIVE_BUCKET%" --context sqsQueueName="%SQS_QUEUE%" if errorlevel 1 (
    echo     [ERROR] Backend infrastructure deployment failed
    exit /b 1
)
echo     [OK] S3 and SQS stacks deployed

echo [INFO] Deploying AS2 Receiver Lambda Stack...
call cdk deploy %AS2_RECEIVER_STACK% --require-approval never --profile %PROFILE% --context account=%ACCOUNT% --context region=%REGION% --context env=%ENVIRONMENT% --context frontendBucketName="%FRONTEND_BUCKET%" --context sendBucketName="%SEND_BUCKET%" --context receiveBucketName="%RECEIVE_BUCKET%" --context sqsQueueName="%SQS_QUEUE%" if errorlevel 1 (
    echo     [ERROR] AS2ReceiverLambdaStack deployment failed
    exit /b 1
)
echo     [OK] AS2 Receiver stack deployed

echo [INFO] Deploying Management API stack...
call cdk deploy %MANAGE_STACK% --require-approval never --profile %PROFILE% --context account=%ACCOUNT% --context region=%REGION% --context env=%ENVIRONMENT% --context frontendBucketName="%FRONTEND_BUCKET%" --context sendBucketName="%SEND_BUCKET%" --context receiveBucketName="%RECEIVE_BUCKET%" --context sqsQueueName="%SQS_QUEUE%" if errorlevel 1 (
    echo     [ERROR] ManageLambdaStack deployment failed
    exit /b 1
)
echo     [OK] Management API stack deployed

cd /d "%PROJECT_ROOT%"

rem Step 4: Deploy frontend
set /a CURRENT_STEP+=1
echo.
echo [%CURRENT_STEP%/%TOTAL_STEPS%] Deploying frontend...
cd /d "%PROJECT_ROOT%cdk"

call cdk deploy %FRONTEND_STACK% --require-approval never --profile %PROFILE% --context account=%ACCOUNT% --context region=%REGION% --context env=%ENVIRONMENT% --context frontendBucketName="%FRONTEND_BUCKET%" --context sendBucketName="%SEND_BUCKET%" --context receiveBucketName="%RECEIVE_BUCKET%" --context sqsQueueName="%SQS_QUEUE%" if errorlevel 1 (
    echo     [ERROR] Frontend deployment failed
    exit /b 1
)
echo     [OK] Frontend and CloudFront deployed

cd /d "%PROJECT_ROOT%"

rem Display deployment information
echo.
echo ================================================================
echo               DEPLOYMENT COMPLETED SUCCESSFULLY
echo ================================================================
echo.

echo [INFO] Deployment Information:
echo ===============================

rem Get stack outputs using AWS CLI
aws cloudformation describe-stacks --stack-name "%MANAGE_STACK%" --region %REGION% --profile %PROFILE% --query "Stacks[0].Outputs[?OutputKey=='ManageAPIOutput'].OutputValue" --output text > temp_api.txt 2>nul
if exist temp_api.txt (
    set /p API_URL=<temp_api.txt
    if not "!API_URL!"=="" echo Backend API URL: !API_URL!
    del temp_api.txt
)

aws cloudformation describe-stacks --stack-name "%MANAGE_STACK%" --region %REGION% --profile %PROFILE% --query "Stacks[0].Outputs[?OutputKey=='CognitoUserPoolIdOutput'].OutputValue" --output text > temp_pool.txt 2>nul
if exist temp_pool.txt (
    set /p USER_POOL_ID=<temp_pool.txt
    if not "!USER_POOL_ID!"=="" echo Cognito User Pool ID: !USER_POOL_ID!
    del temp_pool.txt
)

aws cloudformation describe-stacks --stack-name "%MANAGE_STACK%" --region %REGION% --profile %PROFILE% --query "Stacks[0].Outputs[?OutputKey=='CognitoUserPoolClientIdOutput'].OutputValue" --output text > temp_client.txt 2>nul
if exist temp_client.txt (
    set /p CLIENT_ID=<temp_client.txt
    if not "!CLIENT_ID!"=="" echo Cognito Client ID: !CLIENT_ID!
    del temp_client.txt
)

aws cloudformation describe-stacks --stack-name "%FRONTEND_STACK%" --region %REGION% --profile %PROFILE% --query "Stacks[0].Outputs[?OutputKey=='WebsiteURL'].OutputValue" --output text > temp_website.txt 2>nul
if exist temp_website.txt (
    set /p WEBSITE_URL=<temp_website.txt
    if not "!WEBSITE_URL!"=="" echo Frontend Website URL: !WEBSITE_URL!
    del temp_website.txt
)

aws cloudformation describe-stacks --stack-name "%FRONTEND_STACK%" --region %REGION% --profile %PROFILE% --query "Stacks[0].Outputs[?OutputKey=='CloudFrontURL'].OutputValue" --output text > temp_cdn.txt 2>nul
if exist temp_cdn.txt (
    set /p CLOUDFRONT_URL=<temp_cdn.txt
    if not "!CLOUDFRONT_URL!"=="" echo CloudFront Distribution URL: !CLOUDFRONT_URL!
    del temp_cdn.txt
)

aws cloudformation describe-stacks --stack-name "%AS2_RECEIVER_STACK%" --region %REGION% --profile %PROFILE% --query "Stacks[0].Outputs[?OutputKey=='AS2ReceiverApiUrl'].OutputValue" --output text > temp_as2receiver.txt 2>nul
if exist temp_as2receiver.txt (
    set /p AS2_RECEIVER_URL=<temp_as2receiver.txt
    if not "!AS2_RECEIVER_URL!"=="" echo AS2 Receiver API URL: !AS2_RECEIVER_URL!
    del temp_as2receiver.txt
)

echo.
echo [SUCCESS] Deployment completed successfully!
echo Your AS2 application is now ready to use.

echo.
echo Next Steps:
echo 1. Access your application at: !CLOUDFRONT_URL!
echo 2. Create a user account by clicking 'Sign Up' on the login page
echo 3. Configure your AS2 partners and certificates

endlocal
exit /b 0
