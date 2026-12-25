package com.clt;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Single entry point running all backend domain modules (identity, order, ...) on one shared gRPC port.
 * Each domain module stays decoupled in its own Gradle subproject so it can still be extracted later.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
@EnableScheduling
public class BeServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(BeServiceApplication.class, args);
    }
}
