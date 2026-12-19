package com.monetra.monetra.marketdata.application.port.out;

import com.monetra.monetra.marketdata.domain.model.InstrumentMarket;
import com.monetra.monetra.shared.domain.model.Currency;
import com.monetra.monetra.shared.domain.model.InstrumentCode;

import java.util.Objects;

/**
 * What to price: the market decides which providers are asked and how the code is turned into their symbol.
 *
 * @param currency currency of the instrument; providers that do not return a currency use it to decide
 *                 whether they can serve the request
 */
public record QuoteRequest(InstrumentMarket market, InstrumentCode code, Currency currency) {

    public QuoteRequest {
        Objects.requireNonNull(market, "market");
        Objects.requireNonNull(code, "code");
        Objects.requireNonNull(currency, "currency");
    }
}
