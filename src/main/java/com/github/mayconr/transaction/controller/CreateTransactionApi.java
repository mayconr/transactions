package com.github.mayconr.transaction.controller;

import com.github.mayconr.transaction.config.ApiExceptionHandler;
import com.github.mayconr.transaction.controller.dto.TransactionRequest;
import com.github.mayconr.transaction.controller.dto.TransactionResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.UUID;

@Tag(name = "Transaction")
public interface CreateTransactionApi {

    @Operation(
            summary = "Create a transaction",
            description = "Creates a USD transaction ensuring idempotency"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Transaction created successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = TransactionResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiExceptionHandler.ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = """
                    Conflict while processing the idempotency key.
                    
                    Returned when:
                    - the original transaction is still being processed
                    - the original transaction was already successfully completed, but the current request payload does not match the original payload associated with the idempotency key
                    """,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiExceptionHandler.ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "503",
                    description = """
                        The original transaction associated with the idempotency key failed.
                        
                        A new attempt may be performed using a different idempotency key.
                        """,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiExceptionHandler.ErrorResponse.class)
                    )
            )
    })
    ResponseEntity<?> createTransaction(
            @RequestBody @Valid TransactionRequest transactionRequest,
            @RequestHeader("Idempotency-Key") UUID idempotencyKey
    );

}
