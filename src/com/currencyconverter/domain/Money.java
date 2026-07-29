package com.currencyconverter.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Immutable Value Object representing an amount of money in a specific currency.
 */
public final class Money {

    private final BigDecimal amount;
    private final Currency currency;

    public Money(BigDecimal amount, Currency currency) {
        if (amount == null) {
            throw new IllegalArgumentException("Amount cannot be null");
        }
        if (currency == null) {
            throw new IllegalArgumentException("Currency cannot be null");
        }
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }
        this.amount = amount.setScale(4, RoundingMode.HALF_UP);
        this.currency = currency;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public Currency getCurrency() {
        return currency;
    }

    public String formatted() {
        BigDecimal display = amount.setScale(2, RoundingMode.HALF_UP);
        return currency.getSymbol() + " " + display.toPlainString() + " (" + currency.name() + ")";
    }

    @Override
    public String toString() {
        return formatted();
    }
}
