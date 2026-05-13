package com.github.mayconr.transaction.repository.model;

import com.github.mayconr.transaction.service.model.SupportedCurrency;

import java.time.LocalDate;

public record ExchangeRateKey(SupportedCurrency currency, LocalDate date) {

    public static ExchangeRateKey of(SupportedCurrency currency, LocalDate date) {
        return new ExchangeRateKey(currency, date);
    }
}
