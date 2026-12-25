package com.clt.config;

import com.clt.common.security.JwtServerInterceptor;
import com.clt.common.security.JwtVerifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.file.Path;

/**
 * Shared JWT verification bean for protected gRPC services.
 * Intentionally NOT @GrpcGlobalServerInterceptor: each protected @GrpcService opts in via
 * {@code @GrpcService(interceptors = JwtServerInterceptor.class)}, keeping auth endpoints public.
 */
@Configuration
public class GrpcSecurityConfig {

    @Bean
    JwtVerifier jwtVerifier(@Value("${jwt.public-key-path}") String publicKey, @Value("${jwt.issuer}") String issuer) {
        return JwtVerifier.fromPem(Path.of(publicKey), issuer);
    }

    @Bean
    JwtServerInterceptor jwtServerInterceptor(JwtVerifier verifier) {
        return new JwtServerInterceptor(verifier);
    }
}
