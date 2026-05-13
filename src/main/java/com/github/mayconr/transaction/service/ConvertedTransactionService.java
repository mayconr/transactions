package com.github.mayconr.transaction.service;

import com.github.mayconr.transaction.service.model.ConvertedTransaction;
import com.github.mayconr.transaction.service.model.SupportedCurrency;

import java.util.Optional;
import java.util.UUID;

public interface ConvertedTransactionService {
    Optional<ConvertedTransaction> findByConvertedTransaction(UUID transactionId, SupportedCurrency currency);
}
