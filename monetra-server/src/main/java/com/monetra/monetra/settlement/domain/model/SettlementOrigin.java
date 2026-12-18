package com.monetra.monetra.settlement.domain.model;

/**
 * Where a settlement entry comes from.
 */
public enum SettlementOrigin {
    /** Entered by the user. */
    MANUAL,
    /** Created from a realized profit or loss of a sold investment. */
    INVESTMENT_SALE
}
