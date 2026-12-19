package com.monetra.monetra.investment.application.port.in;

import com.monetra.monetra.investment.domain.model.InstrumentCode;
import com.monetra.monetra.investment.domain.model.UnitPrice;
import com.monetra.monetra.shared.domain.model.UserId;

import java.time.Instant;
import java.util.Objects;

/**
 * New price of an instrument, built from the marketdata price update event.
 */
public record ApplyInstrumentPriceCommand(UserId ownerId,
                                          InstrumentCode code,
                                          UnitPrice unitPrice,
                                          Instant quotedAt) {

    public ApplyInstrumentPriceCommand {
        Objects.requireNonNull(ownerId, "ownerId");
        Objects.requireNonNull(code, "code");
        Objects.requireNonNull(unitPrice, "unitPrice");
        Objects.requireNonNull(quotedAt, "quotedAt");
    }
}
