package com.github.mayconr.transaction.service;

import com.github.mayconr.transaction.mapper.TransactionMapper;
import com.github.mayconr.transaction.repository.IdempotencyRepository;
import com.github.mayconr.transaction.repository.TransactionRepository;
import com.github.mayconr.transaction.repository.exception.IdempotencyNotAvailableException;
import com.github.mayconr.transaction.service.exception.LockUnavailableException;
import com.github.mayconr.transaction.service.exception.TransactionFailedException;
import com.github.mayconr.transaction.service.model.Transaction;
import com.github.mayconr.transaction.service.model.CreatedTransaction;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
class TransactionServiceImpl implements TransactionService{

    private final RequestHasher requestHasher;
    private final TransactionMapper transactionMapper;

    private final IdempotencyRepository idempotencyRepository;
    private final TransactionRepository transactionRepository;

    @Transactional
    @Override
    public CreatedTransaction save(UUID idempotencyKey, Transaction transaction) {
        final var hash = requestHasher.hash(transaction);
        try {
            idempotencyRepository.tryInsert(idempotencyKey, hash);

            final var transactionId = UUID.randomUUID();
            final var entity = transactionMapper.toEntity(transaction, transactionId);
            final var persistedTransaction = transactionRepository.saveAndFlush(entity);
            final var resultTransaction = transactionMapper.toDomain(persistedTransaction);

            idempotencyRepository.markSuccess(idempotencyKey, transactionId);

            return new CreatedTransaction(resultTransaction);
        } catch (IdempotencyNotAvailableException e) {
            final var idempotency = idempotencyRepository.findByIdempotencyKey(idempotencyKey)
                    .orElseThrow(()->new IllegalStateException("No idempotency record found"));
            if (idempotency.hasFailed()) {
                throw new LockUnavailableException("The original request associated with this idempotency key failed", idempotency.getStatus());
            }

            final var originalTransaction = transactionRepository.findByTransactionId(idempotency.getTransactionId())
                    .map(transactionMapper::toDomain)
                    .orElseThrow(()->new IllegalStateException("No transaction record found"));

            // When the original was success and the payload is the same
            final var isHashValid = hash.equals(idempotency.getRequestHash());
            if (isHashValid) {
                return new CreatedTransaction(originalTransaction);
            }

            // Original was success, but the payload doesn't match
            throw new LockUnavailableException("The idempotency key has already been used with a different request payload",idempotency.getStatus());
        } catch (Exception e) {
            idempotencyRepository.markFailed(idempotencyKey);
            throw new TransactionFailedException("Could not save transaction", e);
        }
    }

}
