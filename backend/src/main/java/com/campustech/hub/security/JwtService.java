package com.campustech.hub.security;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
    private final JwtEncoder encoder;
    private final JwtDecoder decoder;
    private final Duration lifetime;

    public JwtService(@Value("${jwt.secret}") String secret,
                      @Value("${jwt.expiration-ms}") long expirationMs) {
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (secret.isBlank() || bytes.length < 32 || expirationMs < 1000) {
            throw new IllegalArgumentException("JWT_SECRET debe tener al menos 32 bytes y JWT_EXPIRATION_MS al menos 1000");
        }
        SecretKey key = new SecretKeySpec(bytes, "HmacSHA256");
        encoder = NimbusJwtEncoder.withSecretKey(key).build();
        decoder = NimbusJwtDecoder.withSecretKey(key).build();
        lifetime = Duration.ofMillis(expirationMs);
    }

    public String issue(String email) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder().subject(email).issuedAt(now)
                .expiresAt(now.plus(lifetime)).build();
        return encoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
    }

    public String subject(String token) {
        Jwt jwt = decoder.decode(token);
        String subject = jwt.getSubject();
        if (jwt.getExpiresAt() == null || !jwt.getExpiresAt().isAfter(Instant.now())
                || subject == null || subject.isBlank()) {
            throw new BadJwtException("Token inválido o vencido");
        }
        return subject;
    }
}
