package com.monetra.monetra.marketdata.domain.model;

/**
 * Market an instrument is traded on. It decides which price providers are asked and how the
 * {@link com.monetra.monetra.shared.domain.model.InstrumentCode} is turned into each provider's symbol,
 * e.g. {@code XTB} on {@link #GPW} is {@code XTB} on exchange {@code GPW} in Twelve Data and {@code XTB.WA} in Yahoo Finance.
 * <p>
 * A new exchange is added here and in the symbol mapping of the price adapters.
 */
public enum InstrumentMarket {
    GPW(InstrumentType.STOCK),
    DE(InstrumentType.STOCK),
    US(InstrumentType.STOCK),
    CRYPTO(InstrumentType.CRYPTO);

    private final InstrumentType type;

    InstrumentMarket(InstrumentType type) {
        this.type = type;
    }

    public InstrumentType type() {
        return type;
    }
}
