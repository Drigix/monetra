package com.monetra.monetra.settlement.application.port.in;

import com.monetra.monetra.settlement.domain.model.SettlementId;
import com.monetra.monetra.shared.domain.model.UserId;

public interface DeleteSettlementUseCase {

    /**
     * Deletes one entry of the user. Entries created from other modules cannot be deleted here.
     */
    void delete(UserId ownerId, SettlementId settlementId);
}
