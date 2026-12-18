package com.monetra.monetra.settlement.domain.model;

import java.util.Objects;
import java.util.UUID;

/**
 * Links settlement entries created together from one month range (e.g. a monthly salary from A to B).
 * Replaces matching a series by description, as done in the old application.
 */
public record SettlementSeriesId(UUID value) {

    public SettlementSeriesId {
        Objects.requireNonNull(value, "value");
    }

    public static SettlementSeriesId newId() {
        return new SettlementSeriesId(UUID.randomUUID());
    }

    public String asString() {
        return value.toString();
    }

    @Override
    public String toString() {
        return asString();
    }
}
