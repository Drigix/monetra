package com.monetra.monetra.settlement.application.port.in;

/**
 * Which entries an update or a delete applies to (a checkbox on the client).
 */
public enum UpdateScope {
    /** Only the selected entry. */
    SINGLE,
    /** All entries of the series of the selected entry. */
    SERIES
}
