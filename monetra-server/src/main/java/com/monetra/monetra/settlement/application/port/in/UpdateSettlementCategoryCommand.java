package com.monetra.monetra.settlement.application.port.in;

import com.monetra.monetra.settlement.domain.model.SettlementCategoryDescription;
import com.monetra.monetra.settlement.domain.model.SettlementCategoryIcon;
import com.monetra.monetra.settlement.domain.model.SettlementCategoryId;
import com.monetra.monetra.settlement.domain.model.SettlementCategoryName;
import com.monetra.monetra.shared.domain.model.UserId;

import java.util.Objects;

/**
 * Changes a category of a user. System categories cannot be changed.
 *
 * @param description optional, may be {@code null}
 */
public record UpdateSettlementCategoryCommand(UserId ownerId,
                                              SettlementCategoryId categoryId,
                                              SettlementCategoryName name,
                                              SettlementCategoryDescription description,
                                              SettlementCategoryIcon icon) {

    public UpdateSettlementCategoryCommand {
        Objects.requireNonNull(ownerId, "ownerId");
        Objects.requireNonNull(categoryId, "categoryId");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(icon, "icon");
    }
}
