package com.github.mayconr.transaction.service;

import com.github.mayconr.transaction.service.model.SupportedCurrency;
import com.github.mayconr.transaction.service.model.Transaction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class RequestHasherTest {
    @InjectMocks
    private RequestHasher requestHasher;

    @Test
    void shouldGenerateSameHashForEquivalentTransactions() {
        var first = new Transaction(
                null,
                "Test Description",
                new BigDecimal("10.00"),
                Instant.parse("2026-03-31T10:15:30Z"),
                SupportedCurrency.USD);

        var second = new Transaction(
                null,
                "Test Description",
                new BigDecimal("10.00"),
                Instant.parse("2026-03-31T10:15:30Z"),
                SupportedCurrency.USD
        );

        var firstHash = requestHasher.hash(first);
        var secondHash = requestHasher.hash(second);

        assertAll(
                () -> assertEquals(firstHash, secondHash),
                () -> assertEquals(64, firstHash.length())
        );
    }

    @Test
    void shouldGenerateDifferentHashWhenTransactionChanges() {
        var original = new Transaction(
                null,
                "Test Description",
                new BigDecimal("10.00"),
                Instant.parse("2026-03-31T10:15:30Z"),
                SupportedCurrency.USD
        );

        var changed = new Transaction(
                null,
                "Different Description",
                new BigDecimal("10.00"),
                Instant.parse("2026-03-31T10:15:30Z"),
                SupportedCurrency.USD
        );

        var originalHash = requestHasher.hash(original);
        var changedHash = requestHasher.hash(changed);

        assertNotEquals(originalHash, changedHash);
    }

    @Test
    void shouldGenerateDeterministicHash() {
        var transaction = new Transaction(null,"Test Description", new BigDecimal("25.33"), Instant.parse("2026-03-31T10:15:30Z"), SupportedCurrency.USD);

        var firstHash = requestHasher.hash(transaction);
        var secondHash = requestHasher.hash(transaction);

        assertEquals(firstHash, secondHash);
    }
}