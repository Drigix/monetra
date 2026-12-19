package com.monetra.monetra.marketdata.domain.model;

/**
 * Where the latest price of an instrument comes from.
 */
public enum PriceOrigin {
    /** Typed in by the user (also the starting price of a new instrument). */
    MANUAL,
    TWELVE_DATA,
    FINNHUB,
    STOOQ
}
