package com.monetra.monetra.settlement.api.dto;

import com.monetra.monetra.settlement.domain.model.SystemSettlementCategory;

/**
 * @param code        set only for a system category, which cannot be changed; the client translates its name by this
 *                    code. {@code null} for a category of the user, whose name is shown as entered
 * @param description {@code null} when not set
 */
public record SettlementCategoryResponse(String id,
                                         SystemSettlementCategory code,
                                         String name,
                                         String description,
                                         String icon) {
}
