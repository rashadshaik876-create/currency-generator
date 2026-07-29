package com.currencyconverter.domain;

/**
 * Domain model representing a supported currency.
 * Kept intentionally small and immutable, as a Value Object.
 */
public enum Currency {
    USD("US Dollar", "$"),
    EUR("Euro", "€"),
    GBP("British Pound", "£"),
    JPY("Japanese Yen", "¥"),
    INR("Indian Rupee", "₹"),
    AUD("Australian Dollar", "A$"),
    CAD("Canadian Dollar", "C$"),
    CHF("Swiss Franc", "CHF"),
    CNY("Chinese Yuan", "¥"),
    NZD("New Zealand Dollar", "NZ$"),
    SGD("Singapore Dollar", "S$"),
    ZAR("South African Rand", "R");

    private final String displayName;
    private final String symbol;

    Currency(String displayName, String symbol) {
        this.displayName = displayName;
        this.symbol = symbol;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getSymbol() {
        return symbol;
    }

    @Override
    public String toString() {
        return name() + " - " + displayName;
    }
}
