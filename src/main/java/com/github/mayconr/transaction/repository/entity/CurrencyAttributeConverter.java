package com.github.mayconr.transaction.repository.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.Currency;

@Converter(autoApply = true)
public class CurrencyAttributeConverter
        implements AttributeConverter<Currency, String> {

    @Override
    public String convertToDatabaseColumn(Currency currency) {

        return currency == null
                ? null
                : currency.getCurrencyCode();
    }

    @Override
    public Currency convertToEntityAttribute(String value) {

        return value == null
                ? null
                : Currency.getInstance(value);
    }
}
