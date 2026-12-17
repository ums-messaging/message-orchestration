package com.ums.orchestration.adaptor.out.storage;

import com.ums.orchestration.common.code.FileStorageType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.awscore.exception.AwsServiceException;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.core.sync.ResponseTransformer;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

@Slf4j
@Component
@RequiredArgsConstructor
public class AwsS3Repository implements FileRepository {
    private final S3Client s3Client;
    private final String BUCKET_NAME = "ums-proj-bucket-01";

    public AwsS3FileMetadataResponse getFileMetadata(String key) {
        if(!existsFile(key)) {
//            throw FileNotFoundException.of(key);
        }
        HeadObjectResponse response;

        try {
            response = s3Client.headObject(
                    HeadObjectRequest.builder()
                            .bucket(BUCKET_NAME)
                            .key(key)
                            .build()
            );
            return new AwsS3FileMetadataResponse(
                    key,
                    response.contentType(),
                    response.contentLength(),
                    response.lastModified(),
                    response.metadata()
            );
        } catch (NoSuchKeyException e) {
//            throw AmazonS3FileException.of(FileErrorCode.FILE_METADATA_LOAD_FAILED, key, e);
            return null;
        }
    }

    public boolean existsFile(String key) {
        try {
            s3Client.headObject(
                    HeadObjectRequest.builder()
                            .bucket(BUCKET_NAME)
                            .key(key)
                            .build()
            );
            return true;
        } catch (NoSuchKeyException e) {
            return false;
        }
    }

    public String getFileStringContent(String key)  {
        try (InputStream is = getFileContent(key)) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException(e);

//            throw AmazonS3FileException.of(FileErrorCode.FILE_READ_FAIL, key, e);
        }
    }

    public InputStream getFileContent(String key) {
        long startMs = System.currentTimeMillis();
        ResponseInputStream<GetObjectResponse> inputStream = s3Client.getObject(
                GetObjectRequest.builder()
                        .bucket(BUCKET_NAME)
                        .key(key)
                        .build()
        );
        return inputStream;
    }

    public PresigendUrlResponse generateUploadUrl(String objectKey) {
        try {
            S3Presigner presigner = S3Presigner.create();
            PutObjectRequest request = PutObjectRequest.builder()
                    .bucket(BUCKET_NAME)
                    .key(objectKey)
                    .build();

            Duration expiredDuration = Duration.ofHours(3);
            PutObjectPresignRequest presignRequest = PutObjectPresignRequest.builder()
                    .signatureDuration(expiredDuration)
                    .putObjectRequest(request)
                    .build();

            String url = presigner.presignPutObject(presignRequest)
                    .url().toString();

            presigner.close();
            return PresigendUrlResponse.of(objectKey, url, expiredDuration);
        } catch (AwsServiceException e) {
            throw new RuntimeException(e);

//            throw AmazonS3FileException.of(FileErrorCode.UPLOAD_URL_GENERATED_FAIL, objectKey, e);
        }
    }

    public PresigendUrlResponse generateDownloadUrl(String objectKey) {
        S3Presigner presigner = S3Presigner.create();
        GetObjectRequest objectRequest = GetObjectRequest.builder()
                .key(objectKey)
                .bucket(BUCKET_NAME)
                .build();
        Duration expiredDuration = Duration.ofHours(3);

        GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                .signatureDuration(expiredDuration)
                .getObjectRequest(objectRequest)
                .build();

        String url = presigner.presignGetObject(presignRequest).url().toString();

        return PresigendUrlResponse.of(objectKey, url, expiredDuration);
    }

    public void download(String templateKey, Path path) {
        s3Client.getObject(
                GetObjectRequest.builder()
                        .bucket(BUCKET_NAME)
                        .key(templateKey)
                        .build(),
                ResponseTransformer.toFile(path)
        );
    }

    public String upload(File file, String key) {
        PutObjectRequest request = null;
        try {
            request = PutObjectRequest.builder()
                    .bucket(BUCKET_NAME)
                    .key(key)
                    .contentType(Files.probeContentType(file.toPath()))
                    .build();
            s3Client.putObject(
                    request,
                    RequestBody.fromFile(file)
            );

            return key;
        } catch (IOException e) {
            throw new RuntimeException(e);
//            throw AmazonS3FileException.of(FileErrorCode.FILE_UPLOAD_FAIL, key, e);
        }
    }

    @Override
    public boolean supports(FileStorageType storageType) {
        return FileStorageType.S3 == storageType;
    }
}
