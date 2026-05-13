package com.github.mayconr.transaction.repository;

import com.github.mayconr.transaction.repository.entity.TransactionEntity;

import java.util.Optional;
import java.util.UUID;

public interface TransactionRepository {

    TransactionEntity saveAndFlush(TransactionEntity transactionEntity);

    Optional<TransactionEntity> findByTransactionId(UUID transactionId);

}
