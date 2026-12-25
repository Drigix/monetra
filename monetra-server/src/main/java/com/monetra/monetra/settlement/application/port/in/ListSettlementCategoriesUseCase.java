package com.monetra.monetra.settlement.application.port.in;

import com.monetra.monetra.settlement.application.query.SettlementCategoryView;
import com.monetra.monetra.shared.domain.model.UserId;

import java.util.List;

public interface ListSettlementCategoriesUseCase {

    /**
     * System categories and the ones of the user.
     */
    List<SettlementCategoryView> list(UserId ownerId);
}
