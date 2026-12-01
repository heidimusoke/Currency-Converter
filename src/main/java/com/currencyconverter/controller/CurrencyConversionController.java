package com.currencyconverter.controller;

import java.math.BigDecimal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.currencyconverter.dto.ConversionRequest;
import com.currencyconverter.dto.ConversionResponse;
import com.currencyconverter.service.CurrencyConverterService;
import com.currencyconverter.service.ExchangeRateService;

import jakarta.validation.Valid;

/**
 * REST API controller that handles currency conversion requests over HTTP.
 * Exposes endpoints under /api/v1 and delegates rate lookups and math to the service layer.
 */
@RestController
@RequestMapping("/api/v1")
public class CurrencyConversionController {
    // SLF4J logger used to record incoming requests and conversion outcomes
    private static final Logger log = LoggerFactory.getLogger(CurrencyConversionController.class);
    // Service responsible for looking up/validating exchange rates between currency pairs
    private final ExchangeRateService exchangeRateService;
    // Service responsible for performing the conversion calculation using BigDecimal
    private final CurrencyConverterService currencyConverterService;

    // Constructor of both services
    public CurrencyConversionController(ExchangeRateService exchangeRateService,CurrencyConverterService currencyConverterService) {
        this.exchangeRateService = exchangeRateService;
        this.currencyConverterService = currencyConverterService;
    }

    /**
     * Handles POST /api/v1/convert requests.
     *
     * @param request validated JSON body containing fromCurrency, toCurrency, and amount
     * @return HTTP 200 OK with ConversionResponse JSON, or HTTP 400 via GlobalExceptionHandler on error
     */
    @PostMapping("/convert") // Maps HTTP POST requests sent to /api/v1/convert
    public ResponseEntity<ConversionResponse> convert(@Valid @RequestBody ConversionRequest request) {
        log.info("POST /api/v1/convert called: from={}, to={}, amount={}",
                request.fromCurrency(), request.toCurrency(), request.amount());
      
        // Step 1: Retrieve the exchange rate (throws IllegalArgumentException if invalid/unsupported)
        BigDecimal rate = exchangeRateService.getExchangeRate(request.fromCurrency(), request.toCurrency());
        // Step 2: Calculate the converted amount using the retrieved rate and requested amount
        BigDecimal convertedAmount = currencyConverterService.convert(request.amount(), rate);
        
        // Step 3: Normalize the currency codes and build the response object and return it with an HTTP 200 OK status
        ConversionResponse response = new ConversionResponse(
                request.fromCurrency().trim().toUpperCase(),
                request.toCurrency().trim().toUpperCase(),
                request.amount(),
                rate,
                convertedAmount
        );
      
        log.info("Conversion succeeded: {} {} -> {} {} (rate={})",request.amount(), normalizedFrom, convertedAmount, normalizedTo, rate);
        return ResponseEntity.ok(response);
    }
}
