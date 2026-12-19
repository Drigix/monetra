package com.monetra.monetra.investment.domain.model;

/**
 * Where the latest unit price of a market-valued investment comes from.
 */
public enum PriceSourceKind {
    /** An instrument (ticker code) from the marketdata module. */
    INSTRUMENT,
    /** A link that returns the price, e.g. of a gold or silver coin. */
    LINK,
    /** The price is typed in by the user. */
    MANUAL
}
