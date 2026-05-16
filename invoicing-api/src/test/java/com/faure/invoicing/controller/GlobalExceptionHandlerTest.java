package com.faure.invoicing.controller;

import com.faure.invoicing.domain.ArticleService;
import com.faure.invoicing.domain.CatalogClient;
import com.faure.invoicing.domain.CatalogUnavailableException;
import com.faure.invoicing.domain.InvoiceService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({ProductController.class, InvoiceController.class})
@Import({ArticleService.class, InvoiceService.class, GlobalExceptionHandler.class})
class GlobalExceptionHandlerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    CatalogClient catalog;

    @Test
    void unknownProductIdReturns404WithProductNotFoundCode() throws Exception {
        when(catalog.findById(anyInt())).thenReturn(Optional.empty());

        mvc.perform(get("/products/999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("PRODUCT_NOT_FOUND"))
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void emptyBasketReturns400WithBasketEmptyCode() throws Exception {
        mvc.perform(post("/invoices").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lines\": []}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BASKET_EMPTY"));
    }

    @Test
    void invalidLineQuantityReturns400WithValidationFailed() throws Exception {
        mvc.perform(post("/invoices").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lines\": [{\"productId\": 1, \"quantity\": 0}]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors[0].field").value("lines[0].quantity"));
    }

    @Test
    void unknownProductInBasketReturns400WithBasketProductNotFound() throws Exception {
        when(catalog.findById(42)).thenReturn(Optional.empty());

        mvc.perform(post("/invoices").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lines\": [{\"productId\": 42, \"quantity\": 1}]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BASKET_PRODUCT_NOT_FOUND"));
    }

    @Test
    void catalogFailureReturns502WithCatalogUnavailable() throws Exception {
        when(catalog.findAll()).thenThrow(new CatalogUnavailableException("boom", new RuntimeException("net")));

        mvc.perform(get("/products"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.code").value("CATALOG_UNAVAILABLE"));
    }

    @Test
    void unexpectedExceptionReturns500WithInternalError() throws Exception {
        when(catalog.findAll()).thenThrow(new RuntimeException("boom"));

        mvc.perform(get("/products"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value("INTERNAL_ERROR"));
    }
}
