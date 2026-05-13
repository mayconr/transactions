package com.github.mayconr.transaction.service;

import com.github.mayconr.transaction.mapper.TransactionMapper;
import com.github.mayconr.transaction.repository.IdempotencyRepository;
import com.github.mayconr.transaction.repository.TransactionRepository;
import com.github.mayconr.transaction.repository.entity.IdempotencyEntity;
import com.github.mayconr.transaction.repository.entity.TransactionEntity;
import com.github.mayconr.transaction.repository.exception.IdempotencyNotAvailableException;
import com.github.mayconr.transaction.service.exception.LockUnavailableException;
import com.github.mayconr.transaction.service.exception.TransactionFailedException;
import com.github.mayconr.transaction.service.model.CreatedTransaction;
import com.github.mayconr.transaction.service.model.IdempotencyStatus;
import com.github.mayconr.transaction.service.model.Transaction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceImplTest {

    @Mock
    private RequestHasher requestHasher;
    @Mock
    private TransactionMapper transactionMapper;
    @Mock
    private IdempotencyRepository idempotencyRepository;
    @Mock
    private TransactionRepository transactionRepository;
    @InjectMocks
    private TransactionServiceImpl transactionService;

    @Test
    void shouldSaveTransactionSuccessfully() {
        UUID idempotencyKey = UUID.randomUUID();

        Transaction transaction = mock(Transaction.class);
        TransactionEntity entity = mock(TransactionEntity.class);
        TransactionEntity persistedEntity = mock(TransactionEntity.class);
        Transaction resultTransaction = mock(Transaction.class);

        when(requestHasher.hash(transaction)).thenReturn("hash-123");
        when(transactionMapper.toEntity(eq(transaction), any(UUID.class)))
                .thenReturn(entity);
        when(transactionRepository.saveAndFlush(entity))
                .thenReturn(persistedEntity);
        when(transactionMapper.toDomain(persistedEntity))
                .thenReturn(resultTransaction);

        CreatedTransaction result = transactionService.save(idempotencyKey, transaction);

        assertInstanceOf(CreatedTransaction.class, result);
        assertSame(resultTransaction, ((CreatedTransaction) result).transaction());

        verify(idempotencyRepository).tryInsert(idempotencyKey, "hash-123");
        verify(transactionRepository).saveAndFlush(entity);
        verify(idempotencyRepository).markSuccess(eq(idempotencyKey), any(UUID.class));

        verify(idempotencyRepository, never()).markFailed(any());
    }

    @Test
    void shouldReturnOriginalTransactionWhenIdempotencyAlreadyExistsAndHashMatches() {
        UUID idempotencyKey = UUID.randomUUID();
        UUID transactionId = UUID.randomUUID();

        Transaction transaction = mock(Transaction.class);
        TransactionEntity originalEntity = mock(TransactionEntity.class);
        Transaction originalTransaction = mock(Transaction.class);

        IdempotencyEntity idempotency = mock(IdempotencyEntity.class);

        when(requestHasher.hash(transaction)).thenReturn("hash-123");

        doThrow(new IdempotencyNotAvailableException(idempotencyKey))
                .when(idempotencyRepository)
                .tryInsert(idempotencyKey, "hash-123");

        when(idempotencyRepository.findByIdempotencyKey(idempotencyKey))
                .thenReturn(Optional.of(idempotency));

        when(idempotency.hasFailed()).thenReturn(false);
        when(idempotency.getTransactionId()).thenReturn(transactionId);
        when(idempotency.getRequestHash()).thenReturn("hash-123");

        when(transactionRepository.findByTransactionId(transactionId))
                .thenReturn(Optional.of(originalEntity));

        when(transactionMapper.toDomain(originalEntity))
                .thenReturn(originalTransaction);

        CreatedTransaction result = transactionService.save(idempotencyKey, transaction);

        assertInstanceOf(CreatedTransaction.class, result);
        assertSame(originalTransaction, ((CreatedTransaction) result).transaction());

        verify(idempotencyRepository, never()).markFailed(any());
        verify(idempotencyRepository, never()).markSuccess(any(), any());
    }

    @Test
    void shouldThrowLockUnavailableExceptionWhenOriginalRequestFailed() {
        UUID idempotencyKey = UUID.randomUUID();

        Transaction transaction = mock(Transaction.class);
        IdempotencyEntity idempotency = mock(IdempotencyEntity.class);

        when(requestHasher.hash(transaction)).thenReturn("hash-123");

        doThrow(new IdempotencyNotAvailableException(idempotencyKey))
                .when(idempotencyRepository)
                .tryInsert(idempotencyKey, "hash-123");

        when(idempotencyRepository.findByIdempotencyKey(idempotencyKey))
                .thenReturn(Optional.of(idempotency));

        when(idempotency.hasFailed()).thenReturn(true);
        when(idempotency.getStatus()).thenReturn(IdempotencyStatus.FAILED);

        LockUnavailableException exception = assertThrows(LockUnavailableException.class,
                () -> transactionService.save(idempotencyKey, transaction));

        assertEquals(
                "The original request associated with this idempotency key failed",
                exception.getMessage()
        );

        verify(idempotencyRepository, never()).markFailed(any());
    }

    @Test
    void shouldThrowLockUnavailableExceptionWhenHashDoesNotMatch() {
        UUID idempotencyKey = UUID.randomUUID();
        UUID transactionId = UUID.randomUUID();

        Transaction transaction = mock(Transaction.class);
        TransactionEntity originalEntity = mock(TransactionEntity.class);

        IdempotencyEntity idempotency = mock(IdempotencyEntity.class);

        when(requestHasher.hash(transaction)).thenReturn("new-hash");

        doThrow(new IdempotencyNotAvailableException(idempotencyKey))
                .when(idempotencyRepository)
                .tryInsert(idempotencyKey, "new-hash");

        when(idempotencyRepository.findByIdempotencyKey(idempotencyKey))
                .thenReturn(Optional.of(idempotency));

        when(idempotency.hasFailed()).thenReturn(false);
        when(idempotency.getTransactionId()).thenReturn(transactionId);
        when(idempotency.getRequestHash()).thenReturn("original-hash");
        when(idempotency.getStatus()).thenReturn(IdempotencyStatus.SUCCESS);

        when(transactionRepository.findByTransactionId(transactionId))
                .thenReturn(Optional.of(originalEntity));

        when(transactionMapper.toDomain(originalEntity))
                .thenReturn(mock(Transaction.class));

        LockUnavailableException exception = assertThrows(
                LockUnavailableException.class,
                () -> transactionService.save(idempotencyKey, transaction)
        );

        assertEquals("The idempotency key has already been used with a different request payload", exception.getMessage());

        verify(idempotencyRepository, never()).markFailed(any());
    }

    @Test
    void shouldMarkFailedAndThrowTransactionFailedExceptionWhenUnexpectedErrorOccurs() {
        UUID idempotencyKey = UUID.randomUUID();

        Transaction transaction = mock(Transaction.class);

        when(requestHasher.hash(transaction)).thenReturn("hash-123");

        doThrow(new RuntimeException("database error"))
                .when(idempotencyRepository)
                .tryInsert(idempotencyKey, "hash-123");

        TransactionFailedException exception = assertThrows(TransactionFailedException.class, () -> transactionService.save(idempotencyKey, transaction));

        assertEquals("Could not save transaction", exception.getMessage());

        verify(idempotencyRepository).markFailed(idempotencyKey);
    }
}