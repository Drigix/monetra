package com.monetra.monetra.investment.application.port.in;

import com.monetra.monetra.investment.application.query.InvestmentView;

import java.util.List;

/**
 * Internal use case (no REST endpoint), called when marketdata publishes a new instrument price.
 */
public interface ApplyInstrumentPriceUseCase {

    /**
     * Updates every investment of the user attached to the instrument (the old code updated only the first one).
     *
     * @return the updated investments
     */
    List<InvestmentView> applyInstrumentPrice(ApplyInstrumentPriceCommand command);
}
