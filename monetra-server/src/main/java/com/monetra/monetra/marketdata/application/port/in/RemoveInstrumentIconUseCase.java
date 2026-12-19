package com.monetra.monetra.marketdata.application.port.in;

import com.monetra.monetra.marketdata.application.query.InstrumentView;
import com.monetra.monetra.marketdata.domain.model.InstrumentId;
import com.monetra.monetra.shared.domain.model.UserId;

public interface RemoveInstrumentIconUseCase {

    /**
     * Removes the icon; does nothing when the instrument has none.
     */
    InstrumentView removeIcon(UserId ownerId, InstrumentId id);
}
