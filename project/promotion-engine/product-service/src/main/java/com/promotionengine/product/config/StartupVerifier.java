package com.promotionengine.product.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

@Configuration
public class StartupVerifier {
    private static final Logger log = LoggerFactory.getLogger(StartupVerifier.class);

    @Bean
    public CommandLineRunner verifyPorts(Environment env) {
        return args -> {
            String configuredServerPort = env.getProperty("server.port");
            String configuredEurekaPort = env.getProperty("eureka.instance.nonSecurePort");
            String localServerPort = env.getProperty("local.server.port");

            log.info("[StartupVerifier] configured server.port = {}", configuredServerPort);
            log.info("[StartupVerifier] configured eureka.instance.nonSecurePort = {}", configuredEurekaPort);
            log.info("[StartupVerifier] effective local.server.port = {}", localServerPort);

            // If eureka nonSecurePort is set, ensure the actual bound port matches it
            if (configuredEurekaPort != null && localServerPort != null && !configuredEurekaPort.equals(localServerPort)) {
                String msg = String.format("Runtime port (%s) does not match eureka.instance.nonSecurePort (%s). Aborting startup.", localServerPort, configuredEurekaPort);
                log.error("[StartupVerifier] {}", msg);
                // Fail-fast: stop application
                throw new IllegalStateException(msg);
            }

            log.info("[StartupVerifier] Port verification passed.");
        };
    }
}
