package com.arsh459.whatsapp.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("app")
public record AppProperties(
        @Size(min = 32) String accessTokenSecret,
        @Size(min = 32) String refreshTokenSecret,
        Duration accessTokenTtl,
        Duration refreshTokenTtl,
        @NotBlank String clientEndpoint,
        int socketPort,
        @NotBlank String filesBucket,
        @NotBlank String awsRegion,
        String s3Endpoint,
        @NotBlank String defaultPicture,
        @NotBlank String defaultStatus) {
}
