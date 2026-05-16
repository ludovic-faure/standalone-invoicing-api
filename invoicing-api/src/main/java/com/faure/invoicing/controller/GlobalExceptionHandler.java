package com.faure.invoicing.controller;

import com.faure.invoicing.domain.BasketProductNotFoundException;
import com.faure.invoicing.domain.CatalogUnavailableException;
import com.faure.invoicing.domain.ProductNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ProductNotFoundException.class)
    ProblemDetail handleProductNotFound(ProductNotFoundException ex) {
        ProblemDetail pd = problem(HttpStatus.NOT_FOUND, ErrorCode.PRODUCT_NOT_FOUND, ex.getMessage());
        pd.setProperty("productId", ex.productId());
        return pd;
    }

    @ExceptionHandler(BasketProductNotFoundException.class)
    ProblemDetail handleBasketProductNotFound(BasketProductNotFoundException ex) {
        ProblemDetail pd = problem(HttpStatus.BAD_REQUEST, ErrorCode.BASKET_PRODUCT_NOT_FOUND, ex.getMessage());
        pd.setProperty("productId", ex.productId());
        return pd;
    }

    @ExceptionHandler(CatalogUnavailableException.class)
    ProblemDetail handleCatalogUnavailable(CatalogUnavailableException ex) {
        log.warn("Catalog unavailable: {}", ex.getMessage());
        return problem(HttpStatus.BAD_GATEWAY, ErrorCode.CATALOG_UNAVAILABLE, "Upstream catalog is unavailable");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        List<FieldError> fieldErrors = ex.getBindingResult().getFieldErrors();
        boolean basketEmpty = fieldErrors.size() == 1
                && "lines".equals(fieldErrors.getFirst().getField())
                && "NotEmpty".equals(fieldErrors.getFirst().getCode());
        if (basketEmpty) {
            return problem(HttpStatus.BAD_REQUEST, ErrorCode.BASKET_EMPTY, "Basket must contain at least one line");
        }
        ProblemDetail pd = problem(HttpStatus.BAD_REQUEST, ErrorCode.VALIDATION_FAILED, "Request validation failed");
        pd.setProperty("errors", fieldErrors.stream()
                .map(fe -> Map.of(
                        "field", fe.getField(),
                        "message", fe.getDefaultMessage() == null ? "" : fe.getDefaultMessage()))
                .toList());
        return pd;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ProblemDetail handleUnreadableBody(HttpMessageNotReadableException ex) {
        return problem(HttpStatus.BAD_REQUEST, ErrorCode.VALIDATION_FAILED, "Request body could not be parsed");
    }

    @ExceptionHandler(Exception.class)
    ProblemDetail handleUnexpected(Exception ex) {
        log.error("Unhandled exception", ex);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.INTERNAL_ERROR, "Internal error");
    }

    private static ProblemDetail problem(HttpStatus status, ErrorCode code, String detail) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detail);
        pd.setTitle(status.getReasonPhrase());
        pd.setProperty("code", code.name());
        return pd;
    }
}
