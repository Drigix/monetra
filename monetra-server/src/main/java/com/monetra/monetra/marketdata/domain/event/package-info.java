/**
 * Domain events of the marketdata module, exposed to other modules (the investment module follows instrument prices
 * through {@link com.monetra.monetra.marketdata.domain.event.InstrumentPriceUpdated} and detaches investments on
 * {@link com.monetra.monetra.marketdata.domain.event.InstrumentRemoved}).
 */
@NamedInterface("events")
package com.monetra.monetra.marketdata.domain.event;

import org.springframework.modulith.NamedInterface;
