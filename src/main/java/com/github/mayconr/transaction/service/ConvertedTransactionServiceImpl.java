package com.github.mayconr.transaction.service;

import com.github.mayconr.transaction.repository.ExchangeRateRepository;
import com.github.mayconr.transaction.repository.TransactionRepository;
import com.github.mayconr.transaction.service.exception.ExchangeRateNotFoundException;
import com.github.mayconr.transaction.service.exception.ExchangeRateTooOldException;
import com.github.mayconr.transaction.service.model.ConvertedTransaction;
import com.github.mayconr.transaction.service.model.SupportedCurrency;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ConvertedTransactionServiceImpl implements ConvertedTransactionService{

    private final TransactionRepository  transactionRepository;
    private final ExchangeRateRepository exchangeRateRepository;

    @Override
    public Optional<ConvertedTransaction> findByConvertedTransaction(UUID transactionId, SupportedCurrency currency) {
        return transactionRepository.findByTransactionId(transactionId)
                .map(transaction->{
                    // Transaction
                    final var transactionDate = transaction.getTransactionDate().atZone(ZoneOffset.UTC).toLocalDate();
                    final var transactionAmount = transaction.getAmount();

                    // Exchange Data
                    final var exchange = exchangeRateRepository.findLatestByCurrencyAndDate(currency, transactionDate)
                            .orElseThrow(()->new ExchangeRateNotFoundException("Unable to find exchange rate for currency: " + currency + " and transaction date"));
                    final var exchangeRate = exchange.exchangeRate();
                    final var exchangeDate = exchange.recordDate();

                    validateTransactionDate(transactionDate, exchangeDate);

                    final var convertedAmount = transactionAmount.multiply(exchangeRate)
                            .setScale(2, RoundingMode.HALF_EVEN);
                    return new ConvertedTransaction(transaction.getTransactionId(), transaction.getDescription(), transaction.getAmount(), currency.name(), exchangeRate, convertedAmount);
                });
    }

    private void validateTransactionDate(LocalDate transactionDate, LocalDate exchangeDate) {
        if (exchangeDate.isBefore(transactionDate.minusMonths(6))) {
            throw new ExchangeRateTooOldException("Exchange rate is older than 6 months");
        }
    }
}
