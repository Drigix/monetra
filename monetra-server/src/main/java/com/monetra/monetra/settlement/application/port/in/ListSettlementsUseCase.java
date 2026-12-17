package com.monetra.monetra.settlement.application.port.in;

import com.monetra.monetra.settlement.application.query.SettlementView;
import com.monetra.monetra.shared.domain.model.MonthRange;
import com.monetra.monetra.shared.domain.model.UserId;

import java.util.List;

public interface ListSettlementsUseCase {

    /**
     * All entries of the user in the given months, ordered by month.
     */
    List<SettlementView> list(UserId ownerId, MonthRange range);
}
