package com.monetra.monetra.settlement.application.port.in;

import com.monetra.monetra.settlement.application.query.SettlementView;
import com.monetra.monetra.settlement.domain.model.SettlementId;
import com.monetra.monetra.shared.domain.model.UserId;

public interface GetSettlementUseCase {

    SettlementView get(UserId ownerId, SettlementId settlementId);
}
