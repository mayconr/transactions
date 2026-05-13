package com.github.mayconr.transaction.repository;

import com.github.mayconr.transaction.service.model.SupportedCurrency;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.Resource;
import org.springframework.test.util.ReflectionTestUtils;
import tools.jackson.databind.ObjectMapper;

import java.io.ByteArrayInputStream;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExchangeRateRepositoryImplTest {

    @Mock
    private Resource resource;
    private ExchangeRateRepositoryImpl repository;

    @BeforeEach
    void setUp() {
        repository = new ExchangeRateRepositoryImpl(new ObjectMapper());

        ReflectionTestUtils.setField(repository, "resource", resource);
    }

    @Test
    void shouldLoadExchangeRatesAndFindLatestRate() throws Exception {
        // language=json
        String json = """
                {
                  "data": [
                    {
                      "record_date": "2025-12-31",
                      "country_currency_desc": "Brazil-Real",
                      "exchange_rate": "5.477",
                      "effective_date": "2025-12-31"
                    },
                    {
                      "record_date": "2026-03-31",
                      "country_currency_desc": "Brazil-Real",
                      "exchange_rate": "5.254",
                      "effective_date": "2026-03-31"
                    }
                  ]
                }
                """;

        when(resource.getInputStream()).thenReturn(new ByteArrayInputStream(json.getBytes()));
        repository.loadExchangeRates();

        var result = repository.findLatestByCurrencyAndDate(SupportedCurrency.BRL, LocalDate.of(2026, 2, 1));
        assertThat(result).isPresent();
        assertThat(result.get().exchangeRate()).isEqualByComparingTo("5.477");
    }

    @Test
    void shouldReturnLatestRateBeforeDate() throws Exception {
        // language=json
        String json = """
                {
                  "data": [
                    {
                      "record_date": "2025-12-31",
                      "country_currency_desc": "Brazil-Real",
                      "exchange_rate": "5.477",
                      "effective_date": "2025-12-31"
                    },
                    {
                      "record_date": "2026-03-31",
                      "country_currency_desc": "Brazil-Real",
                      "exchange_rate": "5.254",
                      "effective_date": "2026-03-31"
                    }
                  ]
                }
                """;

        when(resource.getInputStream())
                .thenReturn(new ByteArrayInputStream(json.getBytes()));
        repository.loadExchangeRates();

        var result = repository.findLatestByCurrencyAndDate(SupportedCurrency.BRL, LocalDate.of(2026, 4, 1));
        assertThat(result).isPresent();
        assertThat(result.get().exchangeRate()).isEqualByComparingTo("5.254");
    }

    @Test
    void shouldReturnEmptyWhenCurrencyDoesNotExist() throws Exception {
        // language=json
        String json = """
                {
                  "data": []
                }
                """;
        when(resource.getInputStream()).thenReturn(new ByteArrayInputStream(json.getBytes()));
        repository.loadExchangeRates();

        var result = repository.findLatestByCurrencyAndDate(SupportedCurrency.BRL, LocalDate.now());
        assertThat(result).isEmpty();
    }
}