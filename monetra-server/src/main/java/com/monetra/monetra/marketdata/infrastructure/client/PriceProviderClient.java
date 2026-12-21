package com.monetra.monetra.marketdata.infrastructure.client;

import com.monetra.monetra.marketdata.application.port.out.MarketQuote;
import com.monetra.monetra.marketdata.application.port.out.QuoteRequest;
import com.monetra.monetra.marketdata.domain.model.PriceOrigin;

import java.util.Optional;

/**
 * One market data provider. Each provider has its own symbol format, so it turns the market and code
 * into its symbol itself (e.g. {@code XTB} on GPW is {@code XTB.WA} in Yahoo Finance).
 */
public interface PriceProviderClient {

    PriceOrigin origin();

    /**
     * @return empty when this provider cannot price the request (unsupported market, currency or missing API key)
     */
    Optional<String> symbolFor(QuoteRequest request);

    /**
     * Called only when {@link #symbolFor(QuoteRequest)} returned a symbol.
     *
     * @return empty when the provider returned no usable price
     */
    Optional<MarketQuote> fetch(QuoteRequest request, String symbol);
}
