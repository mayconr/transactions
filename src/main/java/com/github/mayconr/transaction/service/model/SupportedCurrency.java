package com.github.mayconr.transaction.service.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@RequiredArgsConstructor
@Getter
public enum SupportedCurrency {
    BRL("Brazil-Real"),
    EUR("Euro Zone-Euro"),
    GBP("United Kingdom-Pound"),
    USD("United States Dollar");

    private final String treasuryDescription;

    public static SupportedCurrency fromTreasuryDescription(String treasuryDescription) {
        return Arrays.stream(values())
                .filter(currency ->
                        currency.treasuryDescription.equalsIgnoreCase(
                                treasuryDescription
                        )
                )
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported currency description: " + treasuryDescription));
    }
}
