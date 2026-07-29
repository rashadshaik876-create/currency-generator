package com.currencyconverter.application;

import com.currencyconverter.domain.ConversionException;
import com.currencyconverter.domain.Currency;
import com.currencyconverter.domain.ExchangeRate;
import com.currencyconverter.domain.Money;
import com.currencyconverter.domain.repository.ExchangeRateRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Application service (use-case layer). Coordinates the domain model and the
 * repository port to perform conversions, and keeps an in-session history.
 */
public class CurrencyConverterService {

    private final ExchangeRateRepository rateRepository;
    private final List<ConversionResult> history = new ArrayList<>();

    public CurrencyConverterService(ExchangeRateRepository rateRepository) {
        this.rateRepository = rateRepository;
    }

    public List<Currency> getSupportedCurrencies() {
        return rateRepository.getSupportedCurrencies();
    }

    public ConversionResult convert(BigDecimal amount, Currency from, Currency to) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ConversionException("Amount must be greater than zero.");
        }

        Money source = new Money(amount, from);
        ExchangeRate rate = rateRepository.getRate(from, to);

        BigDecimal convertedAmount = amount.multiply(rate.getRate())
                .setScale(4, RoundingMode.HALF_UP);
        Money target = new Money(convertedAmount, to);

        ConversionResult result = new ConversionResult(source, target, rate);
        history.add(0, result); // most recent first
        return result;
    }

    public List<ConversionResult> getHistory() {
        return Collections.unmodifiableList(history);
    }

    public void clearHistory() {
        history.clear();
    }
}
