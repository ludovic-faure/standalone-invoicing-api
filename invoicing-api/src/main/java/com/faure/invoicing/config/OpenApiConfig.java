package com.faure.invoicing.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI standaloneInvoicingApi() {
        return new OpenAPI().info(new Info()
                .title("Standalone Invoicing API")
                .version("0.0.1")
                .description("Lists products with TTC prices and turns a basket into an invoice with per-line and total tax breakdown."));
    }
}
