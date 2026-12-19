package com.monetra.monetra.investment.application.port.in;

import com.monetra.monetra.investment.domain.model.InstrumentCode;
import com.monetra.monetra.shared.domain.model.UserId;

/**
 * Internal use case (no REST endpoint), called when the user removes an instrument in marketdata.
 */
public interface DetachInstrumentUseCase {

    /**
     * Switches every investment of this user attached to the instrument to a manual price, keeping the latest quote.
     * Investments of other users are not touched.
     */
    void detachInstrument(UserId ownerId, InstrumentCode code);
}
