package com.monetra.monetra.settlement.application.port.in;

import com.monetra.monetra.settlement.application.query.SettlementView;

import java.util.List;

public interface RecordSettlementUseCase {

    /**
     * @return the created entries, one per month, in ascending month order
     */
    List<SettlementView> record(RecordSettlementCommand command);
}
