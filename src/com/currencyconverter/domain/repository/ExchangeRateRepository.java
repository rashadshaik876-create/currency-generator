package com.currencyconverter.domain.repository;

import com.currencyconverter.domain.Currency;
import com.currencyconverter.domain.ExchangeRate;

import java.util.List;

/**
 * Port (interface) defining how the domain accesses exchange rate data.
 * Infrastructure layer provides the concrete implementation, keeping the
 * domain independent of where rates actually come from (static table,
 * database, or a live web API).
 */
public interface ExchangeRateRepository {

    ExchangeRate getRate(Currency from, Currency to);

    List<Currency> getSupportedCurrencies();
}
