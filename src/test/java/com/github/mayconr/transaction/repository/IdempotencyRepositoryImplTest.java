package com.github.mayconr.transaction.repository;

import com.github.mayconr.transaction.repository.entity.IdempotencyEntity;
import com.github.mayconr.transaction.repository.exception.IdempotencyNotAvailableException;
import com.github.mayconr.transaction.service.model.IdempotencyStatus;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IdempotencyRepositoryImplTest {

    @Mock
    private JdbcTemplate jdbcTemplate;
    @Mock
    private EntityManager entityManager;
    @InjectMocks
    private IdempotencyRepositoryImpl repository;

    @Test
    void shouldFindByIdempotencyKey() {
        UUID idempotencyKey = UUID.randomUUID();

        IdempotencyEntity entity = new IdempotencyEntity();
        entity.setIdempotencyKey(idempotencyKey);

        when(entityManager.find(IdempotencyEntity.class, idempotencyKey))
                .thenReturn(entity);

        Optional<IdempotencyEntity> result =
                repository.findByIdempotencyKey(idempotencyKey);

        assertTrue(result.isPresent());
        assertEquals(idempotencyKey, result.get().getIdempotencyKey());

        verify(entityManager).find(IdempotencyEntity.class, idempotencyKey);
    }

    @Test
    void shouldReturnEmptyWhenIdempotencyKeyDoesNotExist() {
        UUID idempotencyKey = UUID.randomUUID();

        when(entityManager.find(IdempotencyEntity.class, idempotencyKey))
                .thenReturn(null);

        Optional<IdempotencyEntity> result =
                repository.findByIdempotencyKey(idempotencyKey);

        assertTrue(result.isEmpty());

        verify(entityManager).find(IdempotencyEntity.class, idempotencyKey);
    }

    @Test
    void shouldInsertIdempotencyRecord() {
        UUID idempotencyKey = UUID.randomUUID();
        String hash = "hash-123";

        when(jdbcTemplate.update(
                anyString(),
                any(),
                any(),
                any(),
                any()
        )).thenReturn(1);

        repository.tryInsert(idempotencyKey, hash);

        verify(jdbcTemplate).update(
                contains("INSERT INTO transaction_idempotency"),
                any(),
                any(),
                any(),
                any()
        );
    }

    @Test
    void shouldThrowExceptionWhenIdempotencyKeyAlreadyExists() {
        UUID idempotencyKey = UUID.randomUUID();
        String hash = "hash-123";

        when(jdbcTemplate.update(
                anyString(),
                any(),
                any(),
                any(),
                any()
        )).thenThrow(new DuplicateKeyException("duplicate"));

        assertThrows(
                IdempotencyNotAvailableException.class,
                () -> repository.tryInsert(idempotencyKey, hash)
        );
    }

    @Test
    void shouldMarkIdempotencyAsFailed() {
        UUID idempotencyKey = UUID.randomUUID();

        when(jdbcTemplate.update(
                anyString(),
                any(),
                any(),
                any()
        )).thenReturn(1);

        repository.markFailed(idempotencyKey);

        verify(jdbcTemplate).update(
                anyString(),
                any(),
                any(),
                any()
        );
    }

    @Test
    void shouldThrowWhenMarkFailedCannotFindRecord() {
        UUID idempotencyKey = UUID.randomUUID();

        when(jdbcTemplate.update(
                anyString(),
                any(),
                any(),
                any()
        )).thenReturn(0);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> repository.markFailed(idempotencyKey)
        );

        assertEquals("Unable to find idempotency key", exception.getMessage());
    }

    @Test
    void shouldMarkIdempotencyAsSuccess() {
        UUID idempotencyKey = UUID.randomUUID();
        UUID transactionId = UUID.randomUUID();

        IdempotencyEntity entity = new IdempotencyEntity();
        entity.setIdempotencyKey(idempotencyKey);

        when(entityManager.find(IdempotencyEntity.class, idempotencyKey))
                .thenReturn(entity);

        repository.markSuccess(idempotencyKey, transactionId);

        assertEquals(IdempotencyStatus.SUCCESS, entity.getStatus());
        assertEquals(transactionId, entity.getTransactionId());
        assertNotNull(entity.getProcessedAt());

        verify(entityManager).find(IdempotencyEntity.class, idempotencyKey);
    }

    @Test
    void shouldThrowWhenMarkSuccessCannotFindRecord() {
        UUID idempotencyKey = UUID.randomUUID();
        UUID transactionId = UUID.randomUUID();

        when(entityManager.find(IdempotencyEntity.class, idempotencyKey))
                .thenReturn(null);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> repository.markSuccess(idempotencyKey, transactionId)
        );

        assertEquals(
                "Unable to find idempotency key",
                exception.getMessage()
        );
    }
}