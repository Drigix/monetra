package com.monetra.monetra.marketdata.domain.event;

import com.monetra.monetra.shared.domain.model.Currency;
import com.monetra.monetra.shared.domain.model.InstrumentCode;
import com.monetra.monetra.shared.domain.model.UserId;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * Published whenever the price of an instrument changes: when it is added, when the user types in a new price
 * and when a price is fetched from a provider. The investment module updates every investment of the owner
 * attached to {@code code}.
 * <p>
 * Uses only plain and shared types, so listeners in other modules do not depend on the marketdata domain model.
 *
 * @param price price of one unit, greater than zero, scale 8
 */
public record InstrumentPriceUpdated(UserId ownerId,
                                     InstrumentCode code,
                                     BigDecimal price,
                                     Currency currency,
                                     Instant quotedAt) {

    public InstrumentPriceUpdated {
        Objects.requireNonNull(ownerId, "ownerId");
        Objects.requireNonNull(code, "code");
        Objects.requireNonNull(price, "price");
        Objects.requireNonNull(currency, "currency");
        Objects.requireNonNull(quotedAt, "quotedAt");
    }
}
