package com.currencyconverter.domain;

/**
 * Thrown when a currency conversion cannot be completed
 * (e.g. missing exchange rate, invalid input).
 */
public class ConversionException extends RuntimeException {
    public ConversionException(String message) {
        super(message);
    }

    public ConversionException(String message, Throwable cause) {
        super(message, cause);
    }
}
