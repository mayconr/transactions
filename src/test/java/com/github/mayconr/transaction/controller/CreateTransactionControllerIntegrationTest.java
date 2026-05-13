package com.github.mayconr.transaction.controller;

import com.github.mayconr.transaction.controller.dto.TransactionRequest;
import com.github.mayconr.transaction.controller.dto.TransactionResponse;
import com.github.mayconr.transaction.repository.IdempotencyRepository;
import com.github.mayconr.transaction.repository.TransactionRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("integration-test")
class CreateTransactionControllerIntegrationTest {

    @Autowired
    private TransactionRepository transactionRepository;
    @Autowired
    private IdempotencyRepository idempotencyRepository;

    @LocalServerPort
    private int port;
    private RestClient restClient;

    @BeforeEach
    void setup() {
        this.restClient = RestClient.builder()
                .baseUrl("http://localhost:" + port)
                .build();
    }

    @Test
    void shouldCreateTransactionSuccessfully() {
        var request = request("Description", "25.333");
        var response = createTransaction(request).getBody();
        var transaction = transactionRepository.findByTransactionId(response.transactionId())
                .orElseThrow();

        assertNotNull(transaction);
        assertEquals(new BigDecimal("25.33"), transaction.getAmount());
        assertEquals(request.description(), transaction.getDescription());
        assertEquals(request.transactionDate(), transaction.getTransactionDate());
    }

    @Test
    public void shouldReturnSameTransactionWhenIdempotencyKeyAlreadyExists() {
        var idempotencyKey = UUID.randomUUID();
        var request = request("Description", "25.333");
        var originalResponse = createTransaction(request, idempotencyKey);

        var idempotencyResponse = createTransaction(request, idempotencyKey);

        assertEquals(HttpStatus.OK, originalResponse.getStatusCode());
        assertEquals(HttpStatus.OK, idempotencyResponse.getStatusCode());

        var originalTransaction =  originalResponse.getBody();
        var idempotencyTransaction = idempotencyResponse.getBody();

        assertEquals(originalTransaction.transactionId(), idempotencyTransaction.transactionId());
    }

    @Test
    public void shouldFailWhenDifferentHash() {
        var idempotencyKey = UUID.randomUUID();
        var originalResponse = createTransaction(request("Description", "25"), idempotencyKey);

        var exception = assertThrows(HttpClientErrorException.class, () -> createTransaction(request("Description 2", "25"), idempotencyKey));

        assertEquals(HttpStatus.OK, originalResponse.getStatusCode());
        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
    }

    @Test
    public void shouldFailWhenOriginalTransactionHasError() {
        var idempotencyKey = UUID.randomUUID();
        idempotencyRepository.tryInsert(idempotencyKey, "hash");
        idempotencyRepository.markFailed(idempotencyKey);

        var exception = Assertions.assertThrows(HttpServerErrorException.class, ()->createTransaction(request("Description", "210"), idempotencyKey));
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, exception.getStatusCode());
    }

    private ResponseEntity<TransactionResponse> createTransaction(TransactionRequest request) {
        return createTransaction(request, UUID.randomUUID());
    }

    private ResponseEntity<TransactionResponse> createTransaction(TransactionRequest request, UUID idempotencyKey) {
        return restClient.post()
                .uri("/api/v1/transactions")
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .header("Idempotency-Key", idempotencyKey.toString())
                .body(request)
                .retrieve()
                .toEntity(TransactionResponse.class);
    }

    private TransactionRequest request(
            String description,
            String amount) {
        return new TransactionRequest(
                description,
                new BigDecimal(amount),
                Instant.parse("2026-05-12T17:25:11.648Z")
        );
    }
}