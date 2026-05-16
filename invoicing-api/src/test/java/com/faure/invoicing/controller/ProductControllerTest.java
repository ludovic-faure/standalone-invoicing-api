package com.faure.invoicing.controller;

import com.faure.invoicing.domain.ArticleService;
import com.faure.invoicing.domain.CatalogClient;
import com.faure.invoicing.domain.CatalogProduct;
import com.faure.invoicing.domain.Money;
import com.faure.invoicing.domain.ProductType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
@Import(ArticleService.class)
class ProductControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    CatalogClient catalog;

    @Test
    void getProductsReturnsArticlesWithComputedGross() throws Exception {
        when(catalog.findAll()).thenReturn(List.of(
                new CatalogProduct(3, "Le Petit Prince", ProductType.BOOK, false, Money.of("9.50"))));

        mvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].id").value(3))
                .andExpect(jsonPath("$[0].grossPrice").value(10.45))
                .andExpect(jsonPath("$[0].taxBreakdown[0].code").value("book_vat"))
                .andExpect(jsonPath("$[0].taxBreakdown[0].amount").value(0.95));
    }

    @Test
    void getProductByIdReturnsTheArticle() throws Exception {
        when(catalog.findById(3)).thenReturn(Optional.of(
                new CatalogProduct(3, "Le Petit Prince", ProductType.BOOK, false, Money.of("9.50"))));

        mvc.perform(get("/products/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.label").value("Le Petit Prince"))
                .andExpect(jsonPath("$.grossPrice").value(10.45));
    }
}
