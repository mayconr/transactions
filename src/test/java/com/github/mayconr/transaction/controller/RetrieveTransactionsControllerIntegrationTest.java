package com.github.mayconr.transaction.controller;

import com.github.mayconr.transaction.controller.dto.ConvertedTransactionResponse;
import com.github.mayconr.transaction.repository.ExchangeRateRepository;
import com.github.mayconr.transaction.repository.TransactionRepository;
import com.github.mayconr.transaction.repository.entity.TransactionEntity;
import com.github.mayconr.transaction.repository.model.ExchangeRateData;
import com.github.mayconr.transaction.service.model.SupportedCurrency;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("integration-test")
class RetrieveTransactionsControllerIntegrationTest {

    @LocalServerPort
    private int port;
    private RestClient restClient;

    @Autowired
    private TransactionRepository  transactionRepository;
    @Autowired
    private ExchangeRateRepository exchangeRateRepository;

    @BeforeEach
    void setup() {
        this.restClient = RestClient.builder()
                .baseUrl("http://localhost:" + port)
                .build();
    }

    @Test
    void shouldNotRetrieveAnyTransaction() {
        var exception = Assertions.assertThrows(HttpClientErrorException.class, () -> retrieveTransaction(UUID.randomUUID(), SupportedCurrency.BRL));
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void shouldRetrieveTransactionSuccessfully() {
        final var currency = SupportedCurrency.BRL;
        var transaction = createTransaction(currency, new BigDecimal("10"));

        var response = retrieveTransaction(transaction.getTransactionId(), currency);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        LocalDate date = transaction.getTransactionDate()
                .atZone(ZoneOffset.UTC)
                .toLocalDate();
        var exchangeRate = exchangeRateRepository.findLatestByCurrencyAndDate(SupportedCurrency.BRL, date)
                .orElseThrow();

        var converted = response.getBody();
        assertAll(
                () -> assertEquals(transaction.getTransactionId(), converted.transactionId()),
                () -> assertEquals(transaction.getDescription(), converted.description()),
                () -> assertEquals(new BigDecimal("10.00"), converted.originalAmount()),
                () -> assertEquals(SupportedCurrency.BRL, converted.targetCurrency()),
                () -> assertEquals(expectedConvertedAmount(transaction, exchangeRate), converted.convertedAmount()),
                () -> assertEquals(exchangeRate.exchangeRate(), converted.conversionRate())
        );
    }

    private TransactionEntity createTransaction(
            SupportedCurrency currency,
            BigDecimal amount) {
        var transaction = new TransactionEntity();
        transaction.setTransactionId(UUID.randomUUID());
        transaction.setTransactionDate(Instant.parse("2026-03-31T10:15:30Z"));
        transaction.setCurrency(currency);
        transaction.setDescription("This is a test transaction");
        transaction.setAmount(amount);
        return transactionRepository.saveAndFlush(transaction);
    }

    private ResponseEntity<ConvertedTransactionResponse> retrieveTransaction(UUID transactionId, SupportedCurrency currency) {
        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/v1/transactions/{transactionId}")
                        .queryParam("currency", currency.name())
                        .build(transactionId))
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .toEntity(ConvertedTransactionResponse.class);
    }

    private BigDecimal expectedConvertedAmount(TransactionEntity transaction, ExchangeRateData exchangeRateData) {
        return transaction.getAmount()
                .multiply(exchangeRateData.exchangeRate())
                .setScale(2, RoundingMode.HALF_EVEN);
    }
}