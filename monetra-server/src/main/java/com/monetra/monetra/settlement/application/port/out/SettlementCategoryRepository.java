package com.monetra.monetra.settlement.application.port.out;

import com.monetra.monetra.settlement.domain.model.SettlementCategory;
import com.monetra.monetra.settlement.domain.model.SettlementCategoryId;
import com.monetra.monetra.shared.domain.model.UserId;

import java.util.List;
import java.util.Optional;

/**
 * Persistence of the {@link SettlementCategory} aggregate. A user can see system categories and their own,
 * so a category of another user is never returned.
 */
public interface SettlementCategoryRepository {

    /**
     * Saves a category of a user. System categories cannot be saved.
     */
    SettlementCategory save(SettlementCategory settlementCategory);

    Optional<SettlementCategory> findById(UserId ownerId, SettlementCategoryId id);

    List<SettlementCategory> findAll(UserId ownerId);

    /**
     * Deletes a category of the user. Its settlement entries are kept, without a category.
     */
    void delete(UserId ownerId, SettlementCategoryId id);
}
