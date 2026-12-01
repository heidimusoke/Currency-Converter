package com.currencyconverter.service;

import java.math.BigDecimal;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Service responsible for providing the exchange rates between currency pairs.
 */

@Service
public class ExchangeRateService {
    // SLF4J logger for recording lookups, invalid inputs and unsupported pairs
    private static final Logger log = LoggerFactory.getLogger(ExchangeRateService.class);

    // Exchange rate pairs using Big Decimal strings to avoid floating-point errors
    private static final Map<String, BigDecimal> RATES = Map.of(
            "EUR_TO_USD", new BigDecimal("1.08"),
            "EUR_TO_GBP", new BigDecimal("0.83"),
            "EUR_TO_UGX", new BigDecimal("3980.00"),
            "USD_TO_EUR", new BigDecimal("0.93")
    );
  /**
     * Returns the exchange rate for a given source currency and target currency.
     *
     * @param fromCurrency source currency code (e.g., "EUR", "USD")
     * @param toCurrency   target currency code (e.g., "USD", "EUR")
     * @return the exchange rate as a BigDecimal
     * @throws IllegalArgumentException if inputs are null/blank or the currency pair is unsupported
     */
    public BigDecimal getExchangeRate(String fromCurrency, String toCurrency) {
        // Log the incoming values before validating the inputs
        log.info("Fetching exchange rate from {} to {}", fromCurrency, toCurrency);
        
        // Reject null or empty currency codes and throw exception
        if (fromCurrency == null || fromCurrency.isBlank() || toCurrency == null || toCurrency.isBlank()) {
            log.error("Invalid currency code: from={}, to={}", fromCurrency, toCurrency);
            throw new IllegalArgumentException("Currency codes cannot be null or blank");
        }
        // Normalize casing and whitespace to build a consistent lookup key (e.g., "EUR_TO_USD")
        String key = fromCurrency.trim().toUpperCase() + "_TO_" + toCurrency.trim().toUpperCase();
        // Looking up the rate using the key in the "RATES" map structure
        BigDecimal rate = RATES.get(key);
        // Throw an exception if the pair isn't in RATES
        if (rate == null) {
            log.warn("Unsupported currency pair requested: {}", key);
            throw new IllegalArgumentException("Unsupported currency pair: " + key);
        }
        // Log and return the found rate
        log.info("Found exchange rate for {}: {}", key, rate);
        return rate;
    }
}
