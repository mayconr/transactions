package com.github.mayconr.transaction.repository;

import com.github.mayconr.transaction.repository.model.ExchangeRateData;
import com.github.mayconr.transaction.service.model.SupportedCurrency;

import java.time.LocalDate;
import java.util.Optional;

public interface ExchangeRateRepository {

    Optional<ExchangeRateData> findLatestByCurrencyAndDate(SupportedCurrency currency, LocalDate date);
}
