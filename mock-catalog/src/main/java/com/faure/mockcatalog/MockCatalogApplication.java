package com.faure.mockcatalog;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;

@SpringBootApplication
public class MockCatalogApplication {

    public static void main(String[] args) {
        // Dedicated config name so an integration test running mock-catalog on the
        // invoicing-api test classpath does not pick up the wrong application.yml.
        new SpringApplicationBuilder(MockCatalogApplication.class)
                .properties("spring.config.name:mock-catalog")
                .run(args);
    }
}
