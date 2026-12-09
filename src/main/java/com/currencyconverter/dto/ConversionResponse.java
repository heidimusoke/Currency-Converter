package com.currencyconverter.dto;

import java.math.BigDecimal;

/**
 * Response payload returned after a successful conversion.
 */
public record ConversionResponse(String fromCurrency,String toCurrency,BigDecimal amount,BigDecimal exchangeRate,BigDecimal convertedAmount) {
}
