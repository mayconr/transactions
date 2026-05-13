package com.github.mayconr.transaction.controller;

import com.github.mayconr.transaction.config.ApiExceptionHandler;
import com.github.mayconr.transaction.controller.dto.ConvertedTransactionResponse;
import com.github.mayconr.transaction.service.model.SupportedCurrency;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.UUID;

public interface RetrieveTransactionsApi {

    @Operation(
            summary = "Retrieve transaction",
            description = "Retrieves a transaction and converts the amount to the requested currency."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Transaction successfully retrieved",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ConvertedTransactionResponse.class)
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
                    responseCode = "404",
                    description = "Transaction not found"
            ),
            @ApiResponse(
                    responseCode = "422",
                    description = """
                    Unable to process the requested currency conversion.
                    
                    Returned when:
                    - the exchange rate for the requested currency was not found
                    - the available exchange rate is older than the supported threshold
                    """,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiExceptionHandler.ErrorResponse.class)
                    )
            )
    })
    ResponseEntity<?> findAllTransactions(
            @Parameter(
                    name = "transactionId",
                    description = "Unique transaction identifier",
                    required = true,
                    in = ParameterIn.PATH,
                    example = "550e8400-e29b-41d4-a716-446655440000"
            )
            @PathVariable UUID transactionId,
            @Parameter(
                    name = "currency",
                    description = "Target currency used for conversion",
                    required = true,
                    in = ParameterIn.QUERY,
                    example = "BRL"
            )
            @RequestParam("currency") SupportedCurrency currency);

}
