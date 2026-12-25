package com.clt.identity.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties("jwt")
public record JwtProperties(String issuer, String privateKeyPath, Duration accessTtl, Duration refreshTtl) {}
