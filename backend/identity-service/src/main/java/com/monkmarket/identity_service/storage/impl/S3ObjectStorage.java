package com.monkmarket.identity_service.storage.impl;

import com.monkmarket.identity_service.dto.internal.ObjectMetadata;
import com.monkmarket.identity_service.storage.ObjectStorage;
import com.monkmarket.identity_service.storage.S3StorageProperties;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.*;


import java.net.URL;
import java.time.Duration;

@Component
public class S3ObjectStorage implements ObjectStorage {
    private final S3Client s3;
    private final S3Presigner presigner;
    private final S3StorageProperties properties;

    public S3ObjectStorage(S3Client s3, S3Presigner presigner, S3StorageProperties properties) { this.s3=s3; this.presigner=presigner; this.properties=properties; }


    @Override
    public URL createUploadUrl(String key, String contentType, Duration lifetime) {
        var request = PutObjectRequest.builder().bucket(bucketFor(key)).key(key).contentType(contentType).build();
        return presigner.presignPutObject(PutObjectPresignRequest.builder().signatureDuration(lifetime).putObjectRequest(request).build()).url();
    }

    @Override
    public URL createDownloadUrl(String key, Duration lifetime) {
        var request = GetObjectRequest.builder().bucket(bucketFor(key)).key(key).build();
        return presigner.presignGetObject(GetObjectPresignRequest.builder().signatureDuration(lifetime).getObjectRequest(request).build()).url();
    }

    @Override
    public ObjectMetadata head(String key) {
        HeadObjectResponse r = s3.headObject(HeadObjectRequest.builder().bucket(bucketFor(key)).key(key).build());
        return new ObjectMetadata(r.contentType(), r.contentLength());
    }
    @Override
    public void copy(String sourceKey, String destinationKey) {
        String sourceBucket = bucketFor(sourceKey), destinationBucket = bucketFor(destinationKey);
        s3.copyObject(CopyObjectRequest.builder().copySource(sourceBucket + "/" + sourceKey).destinationBucket(destinationBucket).destinationKey(destinationKey).metadataDirective(MetadataDirective.COPY).build());
    }

    @Override
    public void delete(String key) {
        s3.deleteObject(DeleteObjectRequest.builder().bucket(bucketFor(key)).key(key).build());
    }

    private String bucketFor(String key) { return key.startsWith("tmp/") || key.startsWith("kyc/") ? properties.privateBucket() : properties.publicBucket(); }

}
