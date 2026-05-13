package com.github.mayconr.transaction.mapper;

import com.github.mayconr.transaction.controller.dto.ConvertedTransactionResponse;
import com.github.mayconr.transaction.service.model.ConvertedTransaction;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ConvertedTransactionMapper {

    ConvertedTransactionResponse toResponse(ConvertedTransaction convertedTransaction);

}
