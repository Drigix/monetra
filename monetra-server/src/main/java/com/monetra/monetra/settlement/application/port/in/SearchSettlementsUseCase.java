package com.monetra.monetra.settlement.application.port.in;

import com.monetra.monetra.settlement.application.query.SettlementView;
import com.monetra.monetra.shared.domain.model.UserId;

import java.util.List;

public interface SearchSettlementsUseCase {

    /**
     * Entries of the user whose description contains {@code text}, ignoring case.
     */
    List<SettlementView> search(UserId ownerId, String text);
}
