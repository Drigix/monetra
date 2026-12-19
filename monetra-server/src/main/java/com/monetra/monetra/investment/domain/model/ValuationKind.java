package com.monetra.monetra.investment.domain.model;

/**
 * How the current value of an investment is calculated.
 */
public enum ValuationKind {
    /** Purchase value scaled by the latest unit price (stocks, crypto, gold, silver). */
    MARKET,
    /** Principal with compound interest until maturity (bonds, deposits). */
    INTEREST,
    /** Nominal amount without any return (cash kept aside). */
    NOMINAL
}
