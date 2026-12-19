package com.monetra.monetra.marketdata.application.port.in;

import com.monetra.monetra.marketdata.application.query.InstrumentView;

public interface ReviseInstrumentUseCase {

    InstrumentView revise(ReviseInstrumentCommand command);
}
