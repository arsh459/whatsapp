package com.arsh459.whatsapp.security;

import com.arsh459.whatsapp.config.AppProperties;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.stereotype.Service;

@Service
public class TokenService {

    private final AppProperties properties;
    private final JwtEncoder accessEncoder;
    private final JwtEncoder refreshEncoder;
    private final JwtDecoder accessDecoder;
    private final JwtDecoder refreshDecoder;

    public TokenService(AppProperties properties) {
        this.properties = properties;
        SecretKey accessKey = key(properties.accessTokenSecret());
        SecretKey refreshKey = key(properties.refreshTokenSecret());
        this.accessEncoder = new NimbusJwtEncoder(new ImmutableSecret<>(accessKey));
        this.refreshEncoder = new NimbusJwtEncoder(new ImmutableSecret<>(refreshKey));
        this.accessDecoder = decoder(accessKey);
        this.refreshDecoder = decoder(refreshKey);
    }

    public String createAccessToken(UUID userId) {
        return encode(accessEncoder, userId, properties.accessTokenTtl());
    }

    public String createRefreshToken(UUID userId) {
        return encode(refreshEncoder, userId, properties.refreshTokenTtl());
    }

    public Optional<UUID> verifyAccessToken(String token) {
        return verify(accessDecoder, token);
    }

    public Optional<UUID> verifyRefreshToken(String token) {
        return verify(refreshDecoder, token);
    }

    public JwtDecoder accessTokenDecoder() {
        return accessDecoder;
    }

    private static Optional<UUID> verify(JwtDecoder decoder, String token) {
        try {
            return Optional.of(UUID.fromString(decoder.decode(token).getSubject()));
        } catch (JwtException exception) {
            return Optional.empty();
        }
    }

    private static String encode(JwtEncoder encoder, UUID userId, Duration ttl) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(userId.toString())
                .issuedAt(now)
                .expiresAt(now.plus(ttl))
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    private static JwtDecoder decoder(SecretKey key) {
        return NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
    }

    private static SecretKey key(String secret) {
        return new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }
}
