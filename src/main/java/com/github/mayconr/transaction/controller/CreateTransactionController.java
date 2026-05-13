package com.github.mayconr.transaction.controller;

import com.github.mayconr.transaction.controller.dto.TransactionRequest;
import com.github.mayconr.transaction.mapper.TransactionMapper;
import com.github.mayconr.transaction.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("api/v1/transactions")
@RequiredArgsConstructor
public class CreateTransactionController implements CreateTransactionApi {

    private final TransactionService transactionService;
    private final TransactionMapper transactionMapper;

    @PostMapping
    @Override
    public ResponseEntity<?> createTransaction(@RequestBody @Valid TransactionRequest transactionRequest,
                                               @RequestHeader("Idempotency-Key") UUID idempotencyKey) {
        var domain = transactionMapper.toDomain(transactionRequest);
        var result = transactionService.save(idempotencyKey, domain);
        var created = result.transaction();
        return ResponseEntity.ok(transactionMapper.toResponse(created));
    }
}
