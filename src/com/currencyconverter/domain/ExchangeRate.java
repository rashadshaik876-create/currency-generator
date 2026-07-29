package com.currencyconverter.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents the rate to convert 1 unit of a base currency into a target currency,
 * along with when that rate was recorded.
 */
public final class ExchangeRate {

    private final Currency from;
    private final Currency to;
    private final BigDecimal rate;
    private final LocalDateTime asOf;

    public ExchangeRate(Currency from, Currency to, BigDecimal rate, LocalDateTime asOf) {
        this.from = from;
        this.to = to;
        this.rate = rate;
        this.asOf = asOf;
    }

    public Currency getFrom() {
        return from;
    }

    public Currency getTo() {
        return to;
    }

    public BigDecimal getRate() {
        return rate;
    }

    public LocalDateTime getAsOf() {
        return asOf;
    }

    @Override
    public String toString() {
        return String.format("1 %s = %s %s", from.name(), rate.toPlainString(), to.name());
    }
}
