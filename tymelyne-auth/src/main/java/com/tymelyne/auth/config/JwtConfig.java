package com.tymelyne.auth.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * JWT configuration properties
 */
@Configuration
public class JwtConfig {

    @Value("${jwt.secret:tymelyneSecretKeyForJWTTokenGenerationAndValidation2024}")
    private String secret;

    @Value("${jwt.expiration:86400}") // 24 hours in seconds
    private long expiration;

    @Value("${jwt.issuer:tymelyne}")
    private String issuer;

    public String getSecret() {
        return secret;
    }

    public long getExpiration() {
        return expiration;
    }

    public String getIssuer() {
        return issuer;
    }

    public long getExpirationInMillis() {
        return expiration * 1000;
    }
}
