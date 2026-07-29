package com.currencyconverter.application;

import com.currencyconverter.domain.ExchangeRate;
import com.currencyconverter.domain.Money;

import java.time.format.DateTimeFormatter;

/**
 * Rich result object returned after a conversion, carrying not just the
 * converted amount but supporting context useful for display: the rate
 * applied, when it was recorded, and a human-readable summary.
 */
public final class ConversionResult {

    private static final DateTimeFormatter TS_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final Money original;
    private final Money converted;
    private final ExchangeRate rateUsed;

    public ConversionResult(Money original, Money converted, ExchangeRate rateUsed) {
        this.original = original;
        this.converted = converted;
        this.rateUsed = rateUsed;
    }

    public Money getOriginal() {
        return original;
    }

    public Money getConverted() {
        return converted;
    }

    public ExchangeRate getRateUsed() {
        return rateUsed;
    }

    /** A one-line summary suitable for a history log. */
    public String summaryLine() {
        return String.format("[%s] %s -> %s  (rate: %s)",
                rateUsed.getAsOf().format(TS_FORMAT),
                original.formatted(),
                converted.formatted(),
                rateUsed.getRate().toPlainString());
    }

    /** A multi-line detailed breakdown for the main result panel. */
    public String detailedReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("Conversion Summary\n");
        sb.append("------------------\n");
        sb.append("From:          ").append(original.formatted()).append("\n");
        sb.append("To:            ").append(converted.formatted()).append("\n");
        sb.append("Exchange rate: ").append(rateUsed.toString()).append("\n");
        sb.append("Rate recorded: ").append(rateUsed.getAsOf().format(TS_FORMAT)).append("\n");
        sb.append("Inverse rate:  1 ").append(rateUsed.getTo().name())
                .append(" = ")
                .append(java.math.BigDecimal.ONE.divide(rateUsed.getRate(), 6, java.math.RoundingMode.HALF_UP).toPlainString())
                .append(" ").append(rateUsed.getFrom().name()).append("\n");
        return sb.toString();
    }
}
