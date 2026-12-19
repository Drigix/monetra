package com.monetra.monetra.marketdata.application.port.in;

import com.monetra.monetra.marketdata.application.query.InstrumentView;
import com.monetra.monetra.marketdata.domain.model.InstrumentType;
import com.monetra.monetra.shared.domain.model.UserId;

import java.util.List;

public interface ListInstrumentsUseCase {

    /**
     * Instruments of the user ordered by name.
     *
     * @param type optional, {@code null} returns stocks and cryptocurrencies
     */
    List<InstrumentView> list(UserId ownerId, InstrumentType type);
}
