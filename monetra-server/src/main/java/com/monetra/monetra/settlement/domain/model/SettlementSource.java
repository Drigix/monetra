package com.monetra.monetra.settlement.domain.model;

import com.monetra.monetra.shared.domain.exception.DomainValidationException;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Origin of a settlement entry with an optional reference to the record it was created from.
 * A {@link SettlementOrigin#MANUAL} entry has no reference; an {@link SettlementOrigin#INVESTMENT_SALE}
 * entry always references the investment sale, so one sale creates at most one entry.
 */
public record SettlementSource(SettlementOrigin origin, UUID reference) {

    private static final SettlementSource MANUAL = new SettlementSource(SettlementOrigin.MANUAL, null);

    public SettlementSource {
        Objects.requireNonNull(origin, "origin");
        if (origin == SettlementOrigin.MANUAL && reference != null) {
            throw new DomainValidationException("settlement.source.unexpected-reference",
                    "Manual settlement must not have a source reference");
        }
        if (origin != SettlementOrigin.MANUAL && reference == null) {
            throw new DomainValidationException("settlement.source.reference-required",
                    "Settlement created from " + origin + " requires a source reference");
        }
    }

    public static SettlementSource manual() {
        return MANUAL;
    }

    public static SettlementSource investmentSale(UUID saleId) {
        return new SettlementSource(SettlementOrigin.INVESTMENT_SALE, saleId);
    }

    public boolean isManual() {
        return origin == SettlementOrigin.MANUAL;
    }

    public Optional<UUID> referenceValue() {
        return Optional.ofNullable(reference);
    }
}
