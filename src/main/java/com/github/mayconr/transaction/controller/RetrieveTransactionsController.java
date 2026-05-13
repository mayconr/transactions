package com.github.mayconr.transaction.controller;

import com.github.mayconr.transaction.mapper.ConvertedTransactionMapper;
import com.github.mayconr.transaction.service.ConvertedTransactionService;
import com.github.mayconr.transaction.service.model.SupportedCurrency;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Tag(name = "Transaction")
@RestController
@RequestMapping("api/v1/transactions")
@RequiredArgsConstructor
public class RetrieveTransactionsController implements RetrieveTransactionsApi {

    private final ConvertedTransactionService convertedTransactionService;
    private final ConvertedTransactionMapper convertedTransactionMapper;

    @GetMapping("{transactionId}")
    public ResponseEntity<?> findAllTransactions(@PathVariable UUID transactionId,
                                                 @RequestParam("currency") SupportedCurrency currency) {
        return convertedTransactionService.findByConvertedTransaction(transactionId, currency)
                .map(convertedTransactionMapper::toResponse)
                .map(ResponseEntity::ok)
                .orElseGet(()->ResponseEntity.notFound().build());
    }

}
