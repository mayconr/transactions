package com.github.mayconr.transaction.service;

import com.github.mayconr.transaction.service.model.Transaction;
import com.github.mayconr.transaction.service.model.CreatedTransaction;

import java.util.UUID;

public interface TransactionService {

    CreatedTransaction save(UUID idempotencyKey, Transaction transaction);

}
