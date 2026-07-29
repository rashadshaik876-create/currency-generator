package com.currencyconverter.infrastructure;

import com.currencyconverter.domain.ConversionException;
import com.currencyconverter.domain.Currency;
import com.currencyconverter.domain.ExchangeRate;
import com.currencyconverter.domain.repository.ExchangeRateRepository;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Infrastructure adapter implementing ExchangeRateRepository using a static,
 * in-memory table of rates (all quoted against USD as the base currency).
 *
 * This keeps the project runnable offline with no external dependencies.
 * To use live rates instead, implement ExchangeRateRepository with an
 * HTTP client call to a provider such as exchangerate-api.com or
 * open.er-api.com, and swap the implementation in Main.java.
 */
public class InMemoryExchangeRateRepository implements ExchangeRateRepository {

    // Rates expressed as "1 USD = X of currency"
    private final Map<Currency, BigDecimal> ratesToUsdBase = new EnumMap<>(Currency.class);
    private final LocalDateTime lastUpdated = LocalDateTime.now();

    public InMemoryExchangeRateRepository() {
        ratesToUsdBase.put(Currency.USD, new BigDecimal("1.00"));
        ratesToUsdBase.put(Currency.EUR, new BigDecimal("0.9200"));
        ratesToUsdBase.put(Currency.GBP, new BigDecimal("0.7800"));
        ratesToUsdBase.put(Currency.JPY, new BigDecimal("155.30"));
        ratesToUsdBase.put(Currency.INR, new BigDecimal("83.50"));
        ratesToUsdBase.put(Currency.AUD, new BigDecimal("1.5100"));
        ratesToUsdBase.put(Currency.CAD, new BigDecimal("1.3600"));
        ratesToUsdBase.put(Currency.CHF, new BigDecimal("0.8800"));
        ratesToUsdBase.put(Currency.CNY, new BigDecimal("7.2400"));
        ratesToUsdBase.put(Currency.NZD, new BigDecimal("1.6400"));
        ratesToUsdBase.put(Currency.SGD, new BigDecimal("1.3400"));
        ratesToUsdBase.put(Currency.ZAR, new BigDecimal("18.2000"));
    }

    @Override
    public ExchangeRate getRate(Currency from, Currency to) {
        BigDecimal fromRate = ratesToUsdBase.get(from);
        BigDecimal toRate = ratesToUsdBase.get(to);

        if (fromRate == null || toRate == null) {
            throw new ConversionException("Exchange rate not available for " + from + " -> " + to);
        }

        // Convert via USD: (1 / fromRate) * toRate = rate for 1 unit of 'from' in 'to'
        BigDecimal rate = toRate.divide(fromRate, MathContext.DECIMAL64)
                .setScale(6, RoundingMode.HALF_UP);

        return new ExchangeRate(from, to, rate, lastUpdated);
    }

    @Override
    public List<Currency> getSupportedCurrencies() {
        return List.of(Currency.values());
    }
}
