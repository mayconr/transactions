package com.github.mayconr.transaction.controller.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.Length;

import java.math.BigDecimal;
import java.time.Instant;

public record TransactionRequest(@NotBlank @Length(max = 50) String description, @Min(0) BigDecimal amount, Instant transactionDate) {
}
