package com.github.mayconr.transaction.service.model;

import java.math.BigDecimal;
import java.util.UUID;

public record ConvertedTransaction(
        UUID transactionId,
        String description,
        BigDecimal originalAmount,
        String targetCurrency,
        BigDecimal conversionRate,
        BigDecimal convertedAmount
) {
}
