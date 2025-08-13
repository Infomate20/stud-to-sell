package com.studhelp.StudToSELL.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "app.jwt")
public class JwtConfig {

    private String secret = "mySecretKey123456789mySecretKey123456789"; // 256 bits minimum
    private long expiration = 86400000; // 24 heures en millisecondes
    private long refreshExpiration = 604800000; // 7 jours en millisecondes

    // Getters et Setters
    public String getSecret() { return secret; }
    public void setSecret(String secret) { this.secret = secret; }

    public long getExpiration() { return expiration; }
    public void setExpiration(long expiration) { this.expiration = expiration; }

    public long getRefreshExpiration() { return refreshExpiration; }
    public void setRefreshExpiration(long refreshExpiration) { this.refreshExpiration = refreshExpiration; }
}