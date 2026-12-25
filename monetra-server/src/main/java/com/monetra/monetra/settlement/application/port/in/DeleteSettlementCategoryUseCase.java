package com.monetra.monetra.settlement.application.port.in;

import com.monetra.monetra.settlement.domain.model.SettlementCategoryId;
import com.monetra.monetra.shared.domain.model.UserId;

public interface DeleteSettlementCategoryUseCase {

    /**
     * Entries with this category are kept, without a category. System categories cannot be deleted.
     */
    void delete(UserId ownerId, SettlementCategoryId categoryId);
}
