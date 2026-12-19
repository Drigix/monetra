package com.monetra.monetra.marketdata.application.port.in;

import com.monetra.monetra.marketdata.domain.model.InstrumentId;
import com.monetra.monetra.shared.domain.model.UserId;

public interface RemoveInstrumentUseCase {

    /**
     * Removes the instrument with its icon. Attached investments keep their latest price and switch to a manual price.
     */
    void remove(UserId ownerId, InstrumentId id);
}
