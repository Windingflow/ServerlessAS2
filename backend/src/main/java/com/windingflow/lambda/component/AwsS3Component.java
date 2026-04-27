package com.windingflow.lambda.component;


import com.windingflow.lambda.common.exception.AS2Exception;
import com.windingflow.lambda.common.model.StatusCode;
import io.quarkus.runtime.Startup;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * @author xiaojunfeng
 * @description
 * @date 2023/2/8
 */
@Startup
@ApplicationScoped
@Slf4j
public class AwsS3Component {

    S3Client s3Client;

    S3Presigner s3Presigner;

    @ConfigProperty(name = "s3.as2.bucket.in")
    String in;

    @ConfigProperty(name = "s3.as2.bucket.out")
    String out;

    public String getInBucket() {
        return in;
    }

    public String getOutBucket() {
        return out;
    }

    AwsS3Component(S3Client s3Client, S3Presigner s3Presigner) {
        this.s3Client = s3Client;
        this.s3Presigner = s3Presigner;
        // use completable future to load this.seClient.listBuckets()
        CompletableFuture.runAsync(()->{
            log.info("Constructor Initializing s3 client begin");
            this.s3Client.listBuckets();
            log.info("Constructor Initializing s3 client success");
        });
    }
    public static final String DEFAULT_BUCKET_NAME = "ediparser-in";

    public PutObjectResponse putObject(String bucketName, String objectName, InputStream inputStream, String contentType) throws IOException {
        Map<String, String> metadata = new HashMap<String, String>();
        metadata.put("Content-Type", contentType);
        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(objectName)
                .storageClass(StorageClass.STANDARD)
                .metadata(metadata).build();
        byte[] bytes = inputStream.readAllBytes();
        return s3Client.putObject(request,
                RequestBody.fromBytes(bytes));
    }

    public URL getObjectUrl(String bucketName, String objectName) {
        try {
            GetUrlRequest request = GetUrlRequest.builder()
                    .bucket(bucketName)
                    .key(objectName)
                    .build();
            return s3Client.utilities().getUrl(request);
        } catch (S3Exception e) {
            log.error(e.awsErrorDetails().errorMessage());
            throw new AS2Exception(StatusCode.UNKNOWN_EXCEPTION);
        }
    }

    // 通过s3Client获取文件流
    public byte[] getObjectStream(String bucketName, String objectName) {
        try {
            GetObjectRequest request = GetObjectRequest.builder()
                  .bucket(bucketName)
                  .key(objectName)
                  .build();
            return s3Client.getObject(request).readAllBytes();
        } catch (S3Exception e) {
            log.error(e.awsErrorDetails().errorMessage());
            throw new AS2Exception(StatusCode.UNKNOWN_EXCEPTION);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    public String getPreSignedUrl(String bucketName, String key) {
        GetObjectRequest request = GetObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .build();
        GetObjectPresignRequest getObjectPresignRequest = GetObjectPresignRequest.builder()
                .signatureDuration(java.time.Duration.ofHours(2))
                .getObjectRequest(request)
                .build();
        PresignedGetObjectRequest preSignedRequest = s3Presigner.presignGetObject(getObjectPresignRequest);
        return preSignedRequest.url().toString();
    }
}
