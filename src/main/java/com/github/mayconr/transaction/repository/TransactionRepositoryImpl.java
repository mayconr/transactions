package com.github.mayconr.transaction.repository;

import com.github.mayconr.transaction.repository.entity.TransactionEntity;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
class TransactionRepositoryImpl implements TransactionRepository {

    private final EntityManager entityManager;

    @Transactional
    @Override
    public TransactionEntity saveAndFlush(TransactionEntity transactionEntity) {
        entityManager.persist(transactionEntity);
        entityManager.flush();
        return transactionEntity;
    }

    @Override
    public Optional<TransactionEntity> findByTransactionId(UUID transactionId) {
        return Optional.ofNullable(entityManager.find(TransactionEntity.class, transactionId));
    }
}
