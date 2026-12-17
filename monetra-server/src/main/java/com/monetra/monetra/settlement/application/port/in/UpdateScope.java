package com.monetra.monetra.settlement.application.port.in;

/**
 * Which entries an update applies to.
 */
public enum UpdateScope {
    /** Only the selected entry. */
    SINGLE,
    /** All entries of the series of the selected entry, over the month range given in the command. */
    SERIES
}
