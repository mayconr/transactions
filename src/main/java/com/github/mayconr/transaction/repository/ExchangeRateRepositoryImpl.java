package com.github.mayconr.transaction.repository;

import com.github.mayconr.transaction.repository.model.ExchangeRateData;
import com.github.mayconr.transaction.repository.model.ExchangeRateWrapper;
import com.github.mayconr.transaction.service.model.SupportedCurrency;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.time.LocalDate;
import java.util.*;

@Slf4j
@Repository
@RequiredArgsConstructor
public class ExchangeRateRepositoryImpl implements ExchangeRateRepository{

    private final ObjectMapper objectMapper;
    private @Value("${exchange.rates.resource}") Resource resource;
    private Map<SupportedCurrency, NavigableMap<LocalDate, ExchangeRateData>> exchangeRates;

    @PostConstruct
    public void loadExchangeRates() throws IOException {
        exchangeRates = load();
    }

    private Map<SupportedCurrency, NavigableMap<LocalDate, ExchangeRateData>> load() throws IOException {
        var rates = objectMapper.readValue(resource.getInputStream(), ExchangeRateWrapper.class);
        var ratesMap = new HashMap<SupportedCurrency, NavigableMap<LocalDate, ExchangeRateData>>();
        for (ExchangeRateData data : rates.data()) {
            try {
                final var currency = SupportedCurrency.fromTreasuryDescription(data.countryCurrencyDescription());
                ratesMap.computeIfAbsent(currency, ignored -> new TreeMap<>())
                        .put(data.recordDate(), data);
            } catch (IllegalArgumentException e) {
                log.warn("{} is not supported", data.countryCurrencyDescription());
            }
        }
        return Collections.unmodifiableMap(ratesMap);
    }

    @Override
    public Optional<ExchangeRateData> findLatestByCurrencyAndDate(SupportedCurrency currency, LocalDate date) {
        return Optional.ofNullable(exchangeRates.get(currency))
                .map(navMap->navMap.floorEntry(date))
                .map(Map.Entry::getValue);
    }
}
