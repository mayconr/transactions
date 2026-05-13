package com.github.mayconr.transaction.controller;

import com.github.mayconr.transaction.controller.dto.ConvertedTransactionResponse;
import com.github.mayconr.transaction.mapper.ConvertedTransactionMapper;
import com.github.mayconr.transaction.service.ConvertedTransactionService;
import com.github.mayconr.transaction.service.model.ConvertedTransaction;
import com.github.mayconr.transaction.service.model.SupportedCurrency;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RetrieveTransactionsControllerTest {

    @Mock
    private ConvertedTransactionService convertedTransactionService;
    @Mock
    private ConvertedTransactionMapper convertedTransactionMapper;
    @InjectMocks
    private RetrieveTransactionsController retrieveTransactionsController;

    @Test
    void shouldReturnTransactionWhenFound() {
        UUID transactionId = UUID.randomUUID();
        SupportedCurrency currency = SupportedCurrency.BRL;

        ConvertedTransaction convertedTransaction = mock(ConvertedTransaction.class);
        ConvertedTransactionResponse response = mock(ConvertedTransactionResponse.class);

        when(convertedTransactionService.findByConvertedTransaction(transactionId, currency))
                .thenReturn(Optional.of(convertedTransaction));

        when(convertedTransactionMapper.toResponse(convertedTransaction))
                .thenReturn(response);

        ResponseEntity<?> result = retrieveTransactionsController
                .findAllTransactions(transactionId, currency);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertSame(response, result.getBody());

        verify(convertedTransactionService)
                .findByConvertedTransaction(transactionId, currency);

        verify(convertedTransactionMapper)
                .toResponse(convertedTransaction);
    }

    @Test
    void shouldReturnNotFoundWhenTransactionDoesNotExist() {
        UUID transactionId = UUID.randomUUID();
        SupportedCurrency currency = SupportedCurrency.BRL;

        when(convertedTransactionService.findByConvertedTransaction(transactionId, currency))
                .thenReturn(Optional.empty());

        ResponseEntity<?> result = retrieveTransactionsController
                .findAllTransactions(transactionId, currency);

        assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode());
        assertNull(result.getBody());

        verify(convertedTransactionService)
                .findByConvertedTransaction(transactionId, currency);

        verifyNoInteractions(convertedTransactionMapper);
    }
}