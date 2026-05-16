package com.faure.invoicing.controller;

import com.faure.invoicing.domain.ArticleService;
import com.faure.invoicing.domain.CatalogClient;
import com.faure.invoicing.domain.CatalogProduct;
import com.faure.invoicing.domain.InvoiceService;
import com.faure.invoicing.domain.Money;
import com.faure.invoicing.domain.ProductType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(InvoiceController.class)
@Import({ArticleService.class, InvoiceService.class})
class InvoiceControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    CatalogClient catalog;

    @Test
    void postInvoiceReturnsInvoiceWithPerLineAndTotals() throws Exception {
        when(catalog.findById(3)).thenReturn(Optional.of(
                new CatalogProduct(3, "Le Petit Prince", ProductType.BOOK, false, Money.of("9.50"))));
        when(catalog.findById(1)).thenReturn(Optional.of(
                new CatalogProduct(1, "Water", ProductType.FOOD, false, Money.of("1.20"))));

        String body = """
                {"lines": [
                    {"productId": 3, "quantity": 2},
                    {"productId": 1, "quantity": 1}
                ]}
                """;

        mvc.perform(post("/invoices").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lines.length()").value(2))
                .andExpect(jsonPath("$.lines[0].article.id").value(3))
                .andExpect(jsonPath("$.lines[0].article.grossPrice").value(10.45))
                .andExpect(jsonPath("$.lines[0].lineGross").value(20.90))
                .andExpect(jsonPath("$.lines[0].lineTaxes[0].amount").value(1.90))
                .andExpect(jsonPath("$.totalNet").value(20.20))
                .andExpect(jsonPath("$.totalGross").value(22.10))
                .andExpect(jsonPath("$.totalTaxes[0].code").value("book_vat"))
                .andExpect(jsonPath("$.totalTaxes[0].amount").value(1.90));
    }
}
