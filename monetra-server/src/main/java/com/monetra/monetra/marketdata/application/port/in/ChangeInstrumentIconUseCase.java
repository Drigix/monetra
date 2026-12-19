package com.monetra.monetra.marketdata.application.port.in;

import com.monetra.monetra.marketdata.application.query.InstrumentView;
import com.monetra.monetra.marketdata.domain.model.IconContent;
import com.monetra.monetra.marketdata.domain.model.InstrumentId;
import com.monetra.monetra.shared.domain.model.UserId;

public interface ChangeInstrumentIconUseCase {

    /**
     * Stores the uploaded logo, replacing the previous one.
     */
    InstrumentView changeIcon(UserId ownerId, InstrumentId id, IconContent content);
}
