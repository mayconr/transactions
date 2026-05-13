package com.github.mayconr.transaction.repository;

import com.github.mayconr.transaction.repository.entity.TransactionEntity;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionRepositoryImplTest {

    @Mock
    private EntityManager entityManager;
    @InjectMocks
    private TransactionRepositoryImpl transactionRepository;

    @Test
    void shouldSaveAndFlushTransaction() {
        TransactionEntity transactionEntity = new TransactionEntity();
        TransactionEntity result = transactionRepository.saveAndFlush(transactionEntity);

        verify(entityManager).persist(transactionEntity);
        verify(entityManager).flush();

        assertSame(transactionEntity, result);
    }

    @Test
    void shouldFindTransactionById() {
        UUID transactionId = UUID.randomUUID();
        TransactionEntity transactionEntity = new TransactionEntity();

        when(entityManager.find(TransactionEntity.class, transactionId))
                .thenReturn(transactionEntity);

        Optional<TransactionEntity> result =
                transactionRepository.findByTransactionId(transactionId);

        assertTrue(result.isPresent());
        assertEquals(transactionEntity, result.get());

        verify(entityManager).find(TransactionEntity.class, transactionId);
    }

    @Test
    void shouldReturnEmptyWhenTransactionNotFound() {
        UUID transactionId = UUID.randomUUID();

        when(entityManager.find(TransactionEntity.class, transactionId))
                .thenReturn(null);

        Optional<TransactionEntity> result =
                transactionRepository.findByTransactionId(transactionId);

        assertTrue(result.isEmpty());

        verify(entityManager).find(TransactionEntity.class, transactionId);
    }
}