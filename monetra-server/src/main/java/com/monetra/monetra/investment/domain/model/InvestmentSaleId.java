package com.monetra.monetra.investment.domain.model;

import java.util.Objects;
import java.util.UUID;

/**
 * Identifier of an investment sale. Also used by the settlement module to record a sale only once.
 */
public record InvestmentSaleId(UUID value) {

    public InvestmentSaleId {
        Objects.requireNonNull(value, "value");
    }

    public static InvestmentSaleId newId() {
        return new InvestmentSaleId(UUID.randomUUID());
    }

    public String asString() {
        return value.toString();
    }

    @Override
    public String toString() {
        return asString();
    }
}
