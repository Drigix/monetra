package com.monetra.monetra.settlement.application.port.in;

import com.monetra.monetra.settlement.application.query.SettlementCategoryView;

public interface UpdateSettlementCategoryUseCase {

    SettlementCategoryView update(UpdateSettlementCategoryCommand command);
}
