package com.arsh459.whatsapp.file;

import com.arsh459.whatsapp.common.Text;
import com.arsh459.whatsapp.config.AppProperties;
import java.net.URI;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3ClientBuilder;

@Configuration
public class FileStorageConfig {

    @Bean
    S3Client s3Client(AppProperties properties) {
        S3ClientBuilder builder = S3Client.builder().region(Region.of(properties.awsRegion()));
        if (!Text.isEmpty(properties.s3Endpoint())) {
            builder.endpointOverride(URI.create(properties.s3Endpoint()))
                    .forcePathStyle(true)
                    .credentialsProvider(StaticCredentialsProvider.create(
                            AwsBasicCredentials.create("local", "local")));
        }
        return builder.build();
    }
}
