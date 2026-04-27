package com.myorg;

import software.amazon.awscdk.CfnOutput;
import software.amazon.awscdk.RemovalPolicy;
import software.amazon.awscdk.Stack;
import software.amazon.awscdk.StackProps;
import software.amazon.awscdk.services.cloudfront.*;
import software.amazon.awscdk.services.cloudfront.origins.S3BucketOrigin;
import software.amazon.awscdk.services.s3.*;
import software.amazon.awscdk.services.s3.deployment.BucketDeployment;
import software.amazon.awscdk.services.s3.deployment.Source;
import software.constructs.Construct;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class FrontendDeploymentStack extends Stack {

    public FrontendDeploymentStack(final Construct scope, final String id) {
        super(scope, id, null);
    }

    public FrontendDeploymentStack(final Construct scope, final String id, final StackProps props) {
        this(scope, id, props, Collections.emptyMap());
    }

    public FrontendDeploymentStack(final Construct scope, final String id, final StackProps props, final Map<String, String> parameters) {
        super(scope, id, props);

        ResourceNames names = new ResourceNames(this);

        // Create a private S3 bucket (no public access)
        Bucket frontendBucket = Bucket.Builder.create(this, "FrontendBucket")
                .bucketName(names.frontendBucket)
                .blockPublicAccess(BlockPublicAccess.BLOCK_ALL)
                .removalPolicy(RemovalPolicy.DESTROY)
                .autoDeleteObjects(true)
                .build();

        File frontendDir = new File("../frontend");
        // Build the frontend project
        try {
            ProcessBuilder processBuilder = new ProcessBuilder();
            processBuilder.directory(frontendDir);
            System.out.println("Frontend directory" + frontendDir.getAbsolutePath());
            String filePath = frontendDir.getAbsolutePath() + File.separator + ".env.production";
            List<String> envs = new ArrayList<>();
            for (String line : parameters.keySet()) {
                envs.add(String.format("%s=%s", line, parameters.get(line)));
            }
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
                for (String line : envs) {
                    writer.write(line);
                    writer.newLine();
                }
                System.out.println(".env.production file written successfully.");
            } catch (IOException e) {
                e.printStackTrace();
            }
            // Execute npm install first
            if (System.getProperty("os.name").toLowerCase().contains("windows")) {
                processBuilder.command("cmd", "/c", "npm install");
            } else {
                processBuilder.command("bash", "-c", "npm install");
            }
            processBuilder.inheritIO();
            Process installProcess = processBuilder.start();
            int installExitCode = installProcess.waitFor();
            if (installExitCode != 0) {
                System.err.println("npm install failed with exit code: " + installExitCode);
                throw new RuntimeException("npm install failed");
            }
            System.out.println("npm install successful!");

            // Execute npm run build
            if (System.getProperty("os.name").toLowerCase().contains("windows")) {
                processBuilder.command("cmd", "/c", "npm run build");
            } else {
                processBuilder.command("bash", "-c", "npm run build");
            }
            Process buildProcess = processBuilder.start();
            int buildExitCode = buildProcess.waitFor();
            if (buildExitCode == 0) {
                System.out.println("Frontend build successful!");
            } else {
                System.err.println("Frontend build failed with exit code: " + buildExitCode);
                throw new RuntimeException("Frontend build failed");
            }
        } catch (InterruptedException | IOException e) {
            e.printStackTrace();
        }

        // Create CloudFront distribution with Origin Access Control (OAC)
        // S3BucketOrigin.withOriginAccessControl automatically creates OAC and bucket policy
        Distribution distribution = Distribution.Builder.create(this, "MyDistribution")
                .defaultBehavior(BehaviorOptions.builder()
                        .origin(S3BucketOrigin.withOriginAccessControl(frontendBucket))
                        .viewerProtocolPolicy(ViewerProtocolPolicy.REDIRECT_TO_HTTPS)
                        .build())
                .defaultRootObject("index.html")
                .errorResponses(List.of(
                        // Redirect 404 errors to index.html for SPA routing
                        ErrorResponse.builder()
                                .httpStatus(404)
                                .responseHttpStatus(200)
                                .responsePagePath("/index.html")
                                .build(),
                        // Redirect 403 errors to index.html as well
                        ErrorResponse.builder()
                                .httpStatus(403)
                                .responseHttpStatus(200)
                                .responsePagePath("/index.html")
                                .build()
                ))
                .build();

        // Deploy frontend assets to S3
        BucketDeployment.Builder.create(this, "MyFrontendDeployment")
                .sources(List.of(Source.asset("../frontend/dist")))
                .destinationBucket(frontendBucket)
                .distribution(distribution)
                .distributionPaths(List.of("/*"))
                .build();

        // Outputs
        CfnOutput.Builder.create(this, "CloudFrontURL")
                .value("https://" + distribution.getDistributionDomainName())
                .description("The URL of the CloudFront distribution")
                .build();

        CfnOutput.Builder.create(this, "S3BucketName")
                .value(frontendBucket.getBucketName())
                .description("The name of the S3 bucket")
                .build();

    }

}
