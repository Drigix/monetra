package com.monetra.monetra.settlement.api.dto;

import com.monetra.monetra.settlement.domain.model.SettlementCategoryDescription;
import com.monetra.monetra.settlement.domain.model.SettlementCategoryIcon;
import com.monetra.monetra.settlement.domain.model.SettlementCategoryName;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Changes a category of the current user. Every field is replaced, so a missing description is cleared.
 *
 * @param description optional
 * @param icon        icon name without the {@code pi} class, e.g. {@code pi-chart-line}
 */
public record UpdateSettlementCategoryRequest(
        @NotBlank @Size(min = SettlementCategoryName.MIN_LENGTH, max = SettlementCategoryName.MAX_LENGTH) String name,
        @Size(max = SettlementCategoryDescription.MAX_LENGTH) String description,
        @NotBlank @Size(max = SettlementCategoryIcon.MAX_LENGTH) String icon) {
}
