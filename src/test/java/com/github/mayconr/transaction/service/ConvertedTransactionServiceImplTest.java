package com.github.mayconr.transaction.service;

import com.github.mayconr.transaction.repository.ExchangeRateRepository;
import com.github.mayconr.transaction.repository.TransactionRepository;
import com.github.mayconr.transaction.repository.entity.TransactionEntity;
import com.github.mayconr.transaction.repository.model.ExchangeRateData;
import com.github.mayconr.transaction.service.exception.ExchangeRateNotFoundException;
import com.github.mayconr.transaction.service.exception.ExchangeRateTooOldException;
import com.github.mayconr.transaction.service.model.ConvertedTransaction;
import com.github.mayconr.transaction.service.model.SupportedCurrency;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConvertedTransactionServiceImplTest {

    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private ExchangeRateRepository exchangeRateRepository;
    @InjectMocks
    private ConvertedTransactionServiceImpl service;

    @Test
    void shouldReturnConvertedTransaction() {
        UUID transactionId = UUID.randomUUID();

        TransactionEntity transaction = mock(TransactionEntity.class);

        when(transactionRepository.findByTransactionId(transactionId))
                .thenReturn(Optional.of(transaction));

        when(transaction.getTransactionId()).thenReturn(transactionId);
        when(transaction.getDescription()).thenReturn("Purchase");
        when(transaction.getAmount()).thenReturn(new BigDecimal("100.00"));
        when(transaction.getTransactionDate())
                .thenReturn(LocalDateTime.of(2026, 3, 10, 10, 0).toInstant(ZoneOffset.UTC));

        ExchangeRateData exchangeRateData = givenExchangeRate("5.25", LocalDate.of(2026, 3, 10));

        when(exchangeRateRepository.findLatestByCurrencyAndDate(
                SupportedCurrency.BRL,
                LocalDate.of(2026, 3, 10)
        )).thenReturn(Optional.of(exchangeRateData));

        Optional<ConvertedTransaction> result =
                service.findByConvertedTransaction(transactionId, SupportedCurrency.BRL);

        assertTrue(result.isPresent());

        ConvertedTransaction converted = result.get();

        assertEquals(transactionId, converted.transactionId());
        assertEquals("Purchase", converted.description());
        assertEquals(new BigDecimal("100.00"), converted.originalAmount());
        assertEquals("BRL", converted.targetCurrency());
        assertEquals(new BigDecimal("5.25"), converted.conversionRate());
        assertEquals(new BigDecimal("525.00"), converted.convertedAmount());

        verify(transactionRepository).findByTransactionId(transactionId);
        verify(exchangeRateRepository)
                .findLatestByCurrencyAndDate(
                        SupportedCurrency.BRL,
                        LocalDate.of(2026, 3, 10)
                );
    }

    @Test
    void shouldReturnEmptyWhenTransactionDoesNotExist() {
        UUID transactionId = UUID.randomUUID();

        when(transactionRepository.findByTransactionId(transactionId))
                .thenReturn(Optional.empty());

        Optional<ConvertedTransaction> result =
                service.findByConvertedTransaction(transactionId, SupportedCurrency.BRL);

        assertTrue(result.isEmpty());

        verify(transactionRepository).findByTransactionId(transactionId);
        verifyNoInteractions(exchangeRateRepository);
    }

    @Test
    void shouldThrowExceptionWhenExchangeRateNotFound() {
        UUID transactionId = UUID.randomUUID();

        TransactionEntity transaction = mock(TransactionEntity.class);

        when(transactionRepository.findByTransactionId(transactionId))
                .thenReturn(Optional.of(transaction));

        when(transaction.getTransactionDate())
                .thenReturn(LocalDateTime.of(2026, 3, 10, 10, 0).toInstant(ZoneOffset.UTC));

        when(exchangeRateRepository.findLatestByCurrencyAndDate(
                SupportedCurrency.BRL,
                LocalDate.of(2026, 3, 10)
        )).thenReturn(Optional.empty());

        assertThrows(
                ExchangeRateNotFoundException.class,
                () -> service.findByConvertedTransaction(transactionId, SupportedCurrency.BRL)
        );
    }

    @Test
    void shouldThrowExceptionWhenExchangeRateIsOlderThanSixMonths() {
        UUID transactionId = UUID.randomUUID();

        TransactionEntity transaction = mock(TransactionEntity.class);

        when(transactionRepository.findByTransactionId(transactionId))
                .thenReturn(Optional.of(transaction));

        when(transaction.getTransactionDate())
                .thenReturn(LocalDateTime.of(2026, 3, 10, 10, 0).toInstant(ZoneOffset.UTC));

        ExchangeRateData exchangeRateData = givenExchangeRate("5.25", LocalDate.of(2025, 8, 10));

        when(exchangeRateRepository.findLatestByCurrencyAndDate(SupportedCurrency.BRL, LocalDate.of(2026, 3, 10)))
                .thenReturn(Optional.of(exchangeRateData));

        assertThrows(
                ExchangeRateTooOldException.class,
                () -> service.findByConvertedTransaction(transactionId, SupportedCurrency.BRL)
        );
    }

    @Test
    void shouldRoundConvertedAmountUsingHalfEven() {
        UUID transactionId = UUID.randomUUID();

        TransactionEntity transaction = mock(TransactionEntity.class);

        when(transactionRepository.findByTransactionId(transactionId))
                .thenReturn(Optional.of(transaction));

        when(transaction.getTransactionId()).thenReturn(transactionId);
        when(transaction.getDescription()).thenReturn("Purchase");
        when(transaction.getAmount()).thenReturn(new BigDecimal("10.005"));
        when(transaction.getTransactionDate())
                .thenReturn(LocalDateTime.of(2026, 3, 10, 10, 0).toInstant(ZoneOffset.UTC));

        ExchangeRateData exchangeRateData = givenExchangeRate("1.00", LocalDate.of(2026, 3, 10));

        when(exchangeRateRepository.findLatestByCurrencyAndDate(
                SupportedCurrency.BRL,
                LocalDate.of(2026, 3, 10)
        )).thenReturn(Optional.of(exchangeRateData));

        ConvertedTransaction result = service
                .findByConvertedTransaction(transactionId, SupportedCurrency.BRL)
                .orElseThrow();

        assertEquals(new BigDecimal("10.00"), result.convertedAmount());
    }

    private ExchangeRateData givenExchangeRate(String rate, LocalDate date) {
        return new ExchangeRateData(
                "Brazil",
                new BigDecimal(rate),
                date
        );
    }
}