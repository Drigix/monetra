package com.monetra.monetra.settlement.application.port.in;

import com.monetra.monetra.settlement.application.query.SettlementCategoryView;

public interface CreateSettlementCategoryUseCase {

    SettlementCategoryView create(CreateSettlementCategoryCommand command);
}
