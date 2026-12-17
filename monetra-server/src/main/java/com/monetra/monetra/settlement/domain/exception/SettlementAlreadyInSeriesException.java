package com.monetra.monetra.settlement.domain.exception;

import com.monetra.monetra.settlement.domain.model.SettlementId;
import com.monetra.monetra.settlement.domain.model.SettlementSeriesId;
import com.monetra.monetra.shared.domain.exception.ConflictException;

/**
 * Thrown when an entry that already belongs to a series is attached to another one.
 */
public class SettlementAlreadyInSeriesException extends ConflictException {

    public SettlementAlreadyInSeriesException(SettlementId id, SettlementSeriesId seriesId) {
        super("settlement.series.already-assigned", "Settlement " + id + " already belongs to series " + seriesId);
    }
}
