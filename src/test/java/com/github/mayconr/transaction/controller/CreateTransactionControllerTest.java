package com.github.mayconr.transaction.controller;

import com.github.mayconr.transaction.controller.dto.TransactionRequest;
import com.github.mayconr.transaction.controller.dto.TransactionResponse;
import com.github.mayconr.transaction.mapper.TransactionMapper;
import com.github.mayconr.transaction.service.TransactionService;
import com.github.mayconr.transaction.service.model.CreatedTransaction;
import com.github.mayconr.transaction.service.model.Transaction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateTransactionControllerTest {

    @Mock
    private TransactionService transactionService;
    @Mock
    private TransactionMapper transactionMapper;
    @InjectMocks
    private CreateTransactionController controller;

    @Test
    void shouldCreateTransactionSuccessfully() {
        UUID idempotencyKey = UUID.randomUUID();
        TransactionRequest request = mock(TransactionRequest.class);
        Transaction domainRequest = mock(Transaction.class);
        Transaction createdTransaction = mock(Transaction.class);
        TransactionResponse response = mock(TransactionResponse.class);
        CreatedTransaction serviceResult = mock(CreatedTransaction.class);

        when(transactionMapper.toDomain(request))
                .thenReturn(domainRequest);
        when(transactionService.save(idempotencyKey, domainRequest))
                .thenReturn(serviceResult);
        when(serviceResult.transaction())
                .thenReturn(createdTransaction);
        when(transactionMapper.toResponse(createdTransaction))
                .thenReturn(response);

        // act
        ResponseEntity<?> entity =
                controller.createTransaction(request, idempotencyKey);

        // assertions
        assertNotNull(entity);
        assertEquals(HttpStatus.OK, entity.getStatusCode());
        assertSame(response, entity.getBody());

        verify(transactionMapper).toDomain(request);
        verify(transactionService).save(idempotencyKey, domainRequest);
        verify(transactionMapper).toResponse(createdTransaction);

        verifyNoMoreInteractions(
                transactionMapper,
                transactionService
        );
    }
}