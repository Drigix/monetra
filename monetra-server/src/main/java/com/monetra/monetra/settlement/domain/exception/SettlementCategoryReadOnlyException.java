package com.monetra.monetra.settlement.domain.exception;

import com.monetra.monetra.settlement.domain.model.SystemSettlementCategory;
import com.monetra.monetra.shared.domain.exception.ForbiddenException;

/**
 * Thrown when a user tries to change or delete a system category.
 */
public class SettlementCategoryReadOnlyException extends ForbiddenException {

    public SettlementCategoryReadOnlyException(SystemSettlementCategory code) {
        super("settlement.category.read-only", "System category " + code + " cannot be changed");
    }
}
