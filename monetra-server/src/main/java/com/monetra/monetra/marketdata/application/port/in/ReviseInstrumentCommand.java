package com.monetra.monetra.marketdata.application.port.in;

import com.monetra.monetra.marketdata.domain.model.InstrumentId;
import com.monetra.monetra.marketdata.domain.model.InstrumentMarket;
import com.monetra.monetra.marketdata.domain.model.InstrumentName;
import com.monetra.monetra.marketdata.domain.model.InstrumentPrice;
import com.monetra.monetra.shared.domain.model.UserId;

import java.util.Objects;

/**
 * Changes everything except the code. A changed price (or currency) counts as a manual price update.
 */
public record ReviseInstrumentCommand(UserId ownerId,
                                      InstrumentId id,
                                      InstrumentMarket market,
                                      InstrumentName name,
                                      InstrumentPrice price) {

    public ReviseInstrumentCommand {
        Objects.requireNonNull(ownerId, "ownerId");
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(market, "market");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(price, "price");
    }
}
