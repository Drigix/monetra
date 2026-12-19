package com.monetra.monetra.marketdata.application.port.in;

import com.monetra.monetra.marketdata.domain.model.InstrumentMarket;
import com.monetra.monetra.marketdata.domain.model.InstrumentName;
import com.monetra.monetra.marketdata.domain.model.InstrumentPrice;
import com.monetra.monetra.shared.domain.model.InstrumentCode;
import com.monetra.monetra.shared.domain.model.UserId;

import java.util.Objects;

/**
 * Adds a stock or a cryptocurrency with its starting price. The icon is uploaded separately.
 */
public record AddInstrumentCommand(UserId ownerId,
                                   InstrumentMarket market,
                                   InstrumentCode code,
                                   InstrumentName name,
                                   InstrumentPrice price) {

    public AddInstrumentCommand {
        Objects.requireNonNull(ownerId, "ownerId");
        Objects.requireNonNull(market, "market");
        Objects.requireNonNull(code, "code");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(price, "price");
    }
}
