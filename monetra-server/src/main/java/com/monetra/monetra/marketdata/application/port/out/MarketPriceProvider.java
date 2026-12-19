package com.monetra.monetra.marketdata.application.port.out;

import java.util.Optional;

/**
 * Current market price of an instrument. The adapter asks the providers configured for the market
 * (e.g. Twelve Data, then Stooq for GPW) and returns the first usable price.
 */
public interface MarketPriceProvider {

    /**
     * @return empty when no provider returned a usable price
     */
    Optional<MarketQuote> fetchQuote(QuoteRequest request);
}
