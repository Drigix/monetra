package com.monetra.monetra.settlement.application.port.in;

import com.monetra.monetra.settlement.domain.model.SettlementCategoryDescription;
import com.monetra.monetra.settlement.domain.model.SettlementCategoryIcon;
import com.monetra.monetra.settlement.domain.model.SettlementCategoryName;
import com.monetra.monetra.shared.domain.model.UserId;

import java.util.Objects;

/**
 * Creates a category of a user.
 *
 * @param description optional, may be {@code null}
 */
public record CreateSettlementCategoryCommand(
        UserId ownerId,
        SettlementCategoryName name,
        SettlementCategoryDescription description,
        SettlementCategoryIcon icon
) {
    public CreateSettlementCategoryCommand {
        Objects.requireNonNull(ownerId, "ownerId");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(icon, "icon");
    }
}
