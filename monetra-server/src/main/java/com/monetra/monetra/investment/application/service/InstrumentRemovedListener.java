package com.monetra.monetra.investment.application.service;

import com.monetra.monetra.investment.application.port.in.DetachInstrumentUseCase;
import com.monetra.monetra.marketdata.domain.event.InstrumentRemoved;
import lombok.RequiredArgsConstructor;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/**
 * Switches investments attached to a removed instrument to a manual price, keeping their latest quote.
 */
@Component
@RequiredArgsConstructor
public class InstrumentRemovedListener {

    private final DetachInstrumentUseCase detachInstrumentUseCase;

    @ApplicationModuleListener
    public void on(InstrumentRemoved event) {
        detachInstrumentUseCase.detachInstrument(event.ownerId(), event.code());
    }
}
