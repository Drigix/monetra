package com.monetra.monetra.settlement.application.query;

import com.monetra.monetra.settlement.domain.model.SettlementCategory;
import com.monetra.monetra.settlement.domain.model.SettlementCategoryDescription;
import com.monetra.monetra.settlement.domain.model.SystemSettlementCategory;

import java.util.UUID;

/**
 * Read model of one settlement category, returned by the use cases.
 *
 * @param code        set only for a system category; the client translates its name by this code
 * @param description {@code null} when not set
 */
public record SettlementCategoryView(
        UUID id,
        String code,
        String name,
        String description,
        String icon
) {
    public static SettlementCategoryView from(SettlementCategory settlementCategory) {
        return new SettlementCategoryView(
                settlementCategory.id().value(),
                settlementCategory.code().map(SystemSettlementCategory::name).orElse(null),
                settlementCategory.name().value(),
                settlementCategory.description().map(SettlementCategoryDescription::value).orElse(null),
                settlementCategory.icon().value()
        );
    }
}
