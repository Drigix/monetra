package com.monetra.monetra.settlement.application.port.in;

import com.monetra.monetra.settlement.application.query.SettlementView;

public interface UpdateSettlementUseCase {

    /**
     * @return the entry selected by {@code settlementId} after the change
     */
    SettlementView update(UpdateSettlementCommand command);
}
