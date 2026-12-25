package com.monetra.monetra.settlement.domain.exception;

import com.monetra.monetra.settlement.domain.model.SettlementCategoryId;
import com.monetra.monetra.shared.domain.exception.NotFoundException;

/**
 * Thrown when a category does not exist or belongs to another user.
 */
public class SettlementCategoryNotFoundException extends NotFoundException {

    public SettlementCategoryNotFoundException(SettlementCategoryId id) {
        super("settlement.category.not-found", "Settlement category " + id + " not found");
    }
}
