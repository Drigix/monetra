package com.monetra.monetra.settlement.domain.exception;

import com.monetra.monetra.settlement.domain.model.SettlementId;
import com.monetra.monetra.shared.domain.exception.NotFoundException;

/**
 * Settlement does not exist or belongs to another user (both cases look the same to the caller).
 */
public class SettlementNotFoundException extends NotFoundException {

    public SettlementNotFoundException(SettlementId id) {
        super("settlement.not-found", "Settlement " + id + " does not exist");
    }
}
