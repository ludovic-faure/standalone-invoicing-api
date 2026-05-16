package com.faure.invoicing.controller;

import com.faure.invoicing.domain.InvoiceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/invoices")
class InvoiceController {

    private final InvoiceService invoices;

    InvoiceController(InvoiceService invoices) {
        this.invoices = invoices;
    }

    @Operation(summary = "Turn a basket into an invoice with per-line tax breakdown and totals")
    @ApiResponse(responseCode = "200", description = "The invoice")
    @ApiResponse(responseCode = "400", description = "BASKET_EMPTY / BASKET_PRODUCT_NOT_FOUND / VALIDATION_FAILED")
    @ApiResponse(responseCode = "502", description = "CATALOG_UNAVAILABLE — upstream catalog cannot be reached")
    @PostMapping
    InvoiceResponse create(@Valid @RequestBody BasketRequest request) {
        return InvoiceResponse.from(invoices.create(request.toDomain()));
    }
}
