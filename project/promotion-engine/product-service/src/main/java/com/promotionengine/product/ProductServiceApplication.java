package com.promotionengine.product;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.env.PropertySource;
import org.springframework.core.io.ClassPathResource;

@SpringBootApplication
public class ProductServiceApplication {
    private static final Logger log = LoggerFactory.getLogger(ProductServiceApplication.class);

    public static void main(String[] args) throws Exception {
        // Load classpath application.yml to detect configured ports before Spring starts
        try {
            YamlPropertySourceLoader loader = new YamlPropertySourceLoader();
            PropertySource<?> ps = loader.load("applicationConfig: [classpath:/application.yml]",
                    new ClassPathResource("application.yml")).get(0);

            Object configuredServerPort = ps.getProperty("server.port");
            Object configuredEurekaPort = ps.getProperty("eureka.instance.nonSecurePort");

            if (configuredServerPort != null) {
                log.info("Configured server.port in application.yml = {}", configuredServerPort);
            }
            if (configuredEurekaPort != null) {
                log.info("Configured eureka.instance.nonSecurePort in application.yml = {}", configuredEurekaPort);
            }

            // If server.port and eureka.instance.nonSecurePort are different, prefer eureka nonSecurePort to avoid wrong registration
            if (configuredServerPort != null && configuredEurekaPort != null && !configuredServerPort.toString().equals(configuredEurekaPort.toString())) {
                log.warn("server.port ({}) and eureka.instance.nonSecurePort ({}) differ. Forcing server.port to {} to keep registration consistent.", configuredServerPort, configuredEurekaPort, configuredEurekaPort);
                System.setProperty("server.port", configuredEurekaPort.toString());
            }
        } catch (Exception e) {
            log.debug("Could not preload application.yml properties before startup: {}", e.getMessage());
        }

        SpringApplication.run(ProductServiceApplication.class, args);
    }
}
