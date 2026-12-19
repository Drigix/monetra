package com.monetra.monetra.investment.domain.model;

import com.monetra.monetra.shared.domain.model.InstrumentCode;

import java.util.Objects;

/**
 * Price comes from an instrument of the marketdata module. The code is chosen once and never changes.
 */
public record InstrumentPriceSource(InstrumentCode code) implements PriceSource {

    public InstrumentPriceSource {
        Objects.requireNonNull(code, "code");
    }

    @Override
    public PriceSourceKind kind() {
        return PriceSourceKind.INSTRUMENT;
    }
}
