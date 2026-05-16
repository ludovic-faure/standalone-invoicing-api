package com.faure.invoicing;

import com.faure.mockcatalog.MockCatalogApplication;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class EndToEndInvoiceTest {

    private static final ConfigurableApplicationContext MOCK_CATALOG;

    static {
        // Random port avoids collision with locally-running apps; isolated config name keeps
        // mock-catalog from picking up invoicing-api's application.yml on the test classpath.
        SpringApplication app = new SpringApplicationBuilder(MockCatalogApplication.class).build();
        MOCK_CATALOG = app.run("--server.port=0", "--spring.config.name=mock-catalog");
    }

    @AfterAll
    static void stopMockCatalog() {
        MOCK_CATALOG.close();
    }

    @DynamicPropertySource
    static void registerCatalogBaseUrl(DynamicPropertyRegistry registry) {
        Integer port = MOCK_CATALOG.getEnvironment().getProperty("local.server.port", Integer.class);
        registry.add("catalog.base-url", () -> "http://localhost:" + port);
    }

    @Autowired
    MockMvc mvc;

    @Test
    void listsTwelveArticlesWithComputedGrossPrices() throws Exception {
        mvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(12))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].grossPrice").value(1.20));
    }

    @Test
    void getProductByIdComputesGrossPriceAndTaxBreakdown() throws Exception {
        mvc.perform(get("/products/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.label").value("Le Petit Prince (paperback)"))
                .andExpect(jsonPath("$.grossPrice").value(10.45))
                .andExpect(jsonPath("$.taxBreakdown[0].code").value("book_vat"))
                .andExpect(jsonPath("$.taxBreakdown[0].amount").value(0.95));
    }

    @Test
    void postInvoiceComputesPerLineAndTotalsAcrossThreeTaxes() throws Exception {
        String body = """
                {"lines":[
                    {"productId":3,  "quantity":1},
                    {"productId":7,  "quantity":1},
                    {"productId":10, "quantity":1}
                ]}
                """;

        mvc.perform(post("/invoices").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lines.length()").value(3))
                .andExpect(jsonPath("$.lines[0].lineGross").value(10.45))
                .andExpect(jsonPath("$.lines[1].lineGross").value(6.10))
                .andExpect(jsonPath("$.lines[2].lineGross").value(25.00))
                .andExpect(jsonPath("$.totalNet").value(34.55))
                .andExpect(jsonPath("$.totalGross").value(41.55))
                .andExpect(jsonPath("$.totalTaxes[?(@.code=='book_vat')].amount").value(0.95))
                .andExpect(jsonPath("$.totalTaxes[?(@.code=='default_vat')].amount").value(5.05))
                .andExpect(jsonPath("$.totalTaxes[?(@.code=='import_tax')].amount").value(1.00));
    }

    @Test
    void unknownProductReturns404WithProductNotFoundCode() throws Exception {
        mvc.perform(get("/products/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("PRODUCT_NOT_FOUND"));
    }
}
