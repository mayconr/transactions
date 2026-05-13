package com.github.mayconr.transaction.controller.dto;

import com.github.mayconr.transaction.service.model.SupportedCurrency;

import java.math.BigDecimal;
import java.util.UUID;

public record ConvertedTransactionResponse(UUID transactionId,
                                           String description,
                                           BigDecimal originalAmount,
                                           SupportedCurrency targetCurrency,
                                           BigDecimal conversionRate,
                                           BigDecimal convertedAmount) {
}
