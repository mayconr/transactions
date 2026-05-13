package com.github.mayconr.transaction.repository.entity;

import com.github.mayconr.transaction.service.model.IdempotencyStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@Entity
@Table(name = "transaction_idempotency")
public class IdempotencyEntity {

    @Id
    @Column(name = "idempotency_key", nullable = false, length = 100, updatable = false)
    private UUID idempotencyKey;

    @Column(name = "transaction_id")
    private UUID transactionId;

    @Column(name = "request_hash", nullable = false, length = 128)
    private String requestHash;

    @Column(nullable = false, length = 30)
    @Enumerated(EnumType.STRING)
    private IdempotencyStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "processed_at")
    private Instant processedAt;

    public boolean hasFailed() {
        return IdempotencyStatus.FAILED.equals(this.status);
    }
}
