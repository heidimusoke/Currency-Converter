package com.currencyconverter.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Request payload for POST /api/v1/convert.
 */
public record ConversionRequest(
        // Source currency code must not be blank 
        @NotBlank(message = "Source currency is required")
        String fromCurrency,

        // Target currency code must not be blank 
        @NotBlank(message = "Target currency is required")
        String toCurrency,

        // Amount must be present and strictly positive
        @NotNull(message = "Amount is required")
        @Positive(message = "Amount must be greater than zero")
        BigDecimal amount
) {
}
