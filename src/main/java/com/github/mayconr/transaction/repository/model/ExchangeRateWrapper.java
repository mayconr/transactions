package com.github.mayconr.transaction.repository.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record ExchangeRateWrapper(@JsonProperty("data") List<ExchangeRateData> data) {
}
