package com.github.mayconr.transaction.service.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record Transaction(UUID transactionId, String description, BigDecimal amount, Instant transactionDate, SupportedCurrency currency) {
}
