package com.monetra.monetra.settlement.domain.exception;

import com.monetra.monetra.settlement.domain.model.SettlementId;
import com.monetra.monetra.settlement.domain.model.SettlementOrigin;
import com.monetra.monetra.shared.domain.exception.ForbiddenException;

/**
 * Thrown when a user tries to change an entry that is managed by another module,
 * e.g. one created from an investment sale.
 */
public class SettlementReadOnlyException extends ForbiddenException {

    public SettlementReadOnlyException(SettlementId id, SettlementOrigin origin) {
        super("settlement.read-only", "Settlement " + id + " was created from " + origin + " and cannot be changed");
    }
}
