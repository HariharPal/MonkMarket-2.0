package com.monkmarket.identity_service.storage;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

@Configuration
@EnableConfigurationProperties(S3StorageProperties.class)
public class S3StorageConfiguration {
    @Bean S3Client s3Client(S3StorageProperties p) {
        var builder = S3Client.builder().region(Region.of(p.region()));
        if (hasKeys(p)) builder.credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create(p.accessKey(), p.secretKey())));
        else builder.credentialsProvider(DefaultCredentialsProvider.create());
        return builder.build();
    }
    @Bean S3Presigner s3Presigner(S3StorageProperties p) {
        var builder = S3Presigner.builder().region(Region.of(p.region()));
        if (hasKeys(p)) builder.credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create(p.accessKey(), p.secretKey())));
        else builder.credentialsProvider(DefaultCredentialsProvider.create());
        return builder.build();
    }
    private boolean hasKeys(S3StorageProperties p) { return p.accessKey() != null && !p.accessKey().isBlank() && p.secretKey() != null && !p.secretKey().isBlank(); }
}
