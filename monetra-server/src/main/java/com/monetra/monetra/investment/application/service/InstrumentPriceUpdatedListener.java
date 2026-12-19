package com.monetra.monetra.investment.application.service;

import com.monetra.monetra.investment.application.port.in.ApplyInstrumentPriceCommand;
import com.monetra.monetra.investment.application.port.in.ApplyInstrumentPriceUseCase;
import com.monetra.monetra.investment.domain.model.UnitPrice;
import com.monetra.monetra.marketdata.domain.event.InstrumentPriceUpdated;
import lombok.RequiredArgsConstructor;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/**
 * Updates every investment of the owner attached to the instrument when marketdata publishes a new price.
 * Runs after the price change is committed, in its own transaction; the event publication registry retries it.
 */
@Component
@RequiredArgsConstructor
public class InstrumentPriceUpdatedListener {

    private final ApplyInstrumentPriceUseCase applyInstrumentPriceUseCase;

    @ApplicationModuleListener
    public void on(InstrumentPriceUpdated event) {
        applyInstrumentPriceUseCase.applyInstrumentPrice(new ApplyInstrumentPriceCommand(
                event.ownerId(),
                event.code(),
                UnitPrice.of(event.price(), event.currency()),
                event.quotedAt()));
    }
}
