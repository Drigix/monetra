package com.monetra.monetra.marketdata.application.port.in;

import com.monetra.monetra.marketdata.application.query.InstrumentView;

public interface AddInstrumentUseCase {

    /**
     * Publishes the starting price, so investments already attached to this code pick it up.
     */
    InstrumentView add(AddInstrumentCommand command);
}
