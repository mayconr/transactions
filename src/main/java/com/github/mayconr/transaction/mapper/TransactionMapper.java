package com.github.mayconr.transaction.mapper;

import com.github.mayconr.transaction.controller.dto.TransactionRequest;
import com.github.mayconr.transaction.controller.dto.TransactionResponse;
import com.github.mayconr.transaction.repository.entity.TransactionEntity;
import com.github.mayconr.transaction.service.model.Transaction;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface TransactionMapper {

    @Mapping(target = "transactionId", source = "transactionId")
    TransactionEntity toEntity(Transaction transaction, UUID transactionId);

    Transaction toDomain(TransactionEntity entity);

    @Mapping(
            target = "currency",
            expression = "java(com.github.mayconr.transaction.service.model.SupportedCurrency.USD)"
    )
    Transaction toDomain(TransactionRequest request);

    TransactionResponse toResponse(Transaction transaction);

}
