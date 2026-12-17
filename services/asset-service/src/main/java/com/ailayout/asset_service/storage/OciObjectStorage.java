package com.ailayout.asset_service.storage;

import java.io.IOException;
import java.net.URI;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Component
@ConditionalOnProperty(name = "asset.storage.provider", havingValue = "oci")
public class OciObjectStorage implements ObjectStorage {
    private final S3Client client;
    private final String bucket;

    public OciObjectStorage(
            @Value("${asset.storage.oci.endpoint}") String endpoint,
            @Value("${asset.storage.oci.region}") String region,
            @Value("${asset.storage.oci.bucket}") String bucket,
            @Value("${asset.storage.oci.access-key}") String accessKey,
            @Value("${asset.storage.oci.secret-key}") String secretKey) {
        if (endpoint.isBlank() || accessKey.isBlank() || secretKey.isBlank()) {
            throw new IllegalStateException("OCI Object Storage endpoint and customer secret-key credentials are required");
        }
        this.bucket = bucket;
        this.client = S3Client.builder()
                .endpointOverride(URI.create(endpoint))
                .region(Region.of(region))
                .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey, secretKey)))
                .serviceConfiguration(S3Configuration.builder().pathStyleAccessEnabled(true).build())
                .build();
    }

    @Override
    public void store(String objectKey, MultipartFile file) throws IOException {
        try (var input = file.getInputStream()) {
            client.putObject(PutObjectRequest.builder().bucket(bucket).key(objectKey)
                            .contentType(file.getContentType()).build(),
                    RequestBody.fromInputStream(input, file.getSize()));
        } catch (RuntimeException exception) {
            throw new IOException("Could not upload object to OCI", exception);
        }
    }

    @Override
    public Resource load(String objectKey) throws IOException {
        try {
            return new InputStreamResource(client.getObject(GetObjectRequest.builder().bucket(bucket).key(objectKey).build()));
        } catch (RuntimeException exception) {
            throw new IOException("Could not download object from OCI", exception);
        }
    }

    @Override
    public void delete(String objectKey) throws IOException {
        try {
            client.deleteObject(DeleteObjectRequest.builder().bucket(bucket).key(objectKey).build());
        } catch (RuntimeException exception) {
            throw new IOException("Could not delete object from OCI", exception);
        }
    }
}
