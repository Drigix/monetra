package com.monetra.monetra.marketdata.domain.event;

import com.monetra.monetra.shared.domain.model.InstrumentCode;
import com.monetra.monetra.shared.domain.model.UserId;

import java.util.Objects;

/**
 * Published after the user removed an instrument. Investments of the owner attached to {@code code}
 * switch to a manual price and keep their latest quote.
 */
public record InstrumentRemoved(UserId ownerId, InstrumentCode code) {

    public InstrumentRemoved {
        Objects.requireNonNull(ownerId, "ownerId");
        Objects.requireNonNull(code, "code");
    }
}
