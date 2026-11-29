package com.expresspay.merchant.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.kms.KmsClient;
import software.amazon.awssdk.services.kms.KmsClientBuilder;

import java.net.URI;

@Configuration
@EnableConfigurationProperties(KmsProperties.class)
public class KmsConfig {

    @Bean
    public KmsClient kmsClient(KmsProperties properties) {
        KmsClientBuilder builder = KmsClient.builder()
                .region(Region.of(properties.region()));

        // An endpoint is set only for the local emulator.
        // Without it, the SDK talks to real AWS with real credentials.
        if (properties.endpoint() != null && !properties.endpoint().isBlank()) {
            builder.endpointOverride(URI.create(properties.endpoint()))
                    .credentialsProvider(StaticCredentialsProvider.create(
                            AwsBasicCredentials.create("local", "local")));
        }

        return builder.build();
    }
}