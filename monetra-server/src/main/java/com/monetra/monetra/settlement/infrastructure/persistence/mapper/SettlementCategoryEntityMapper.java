package com.monetra.monetra.settlement.infrastructure.persistence.mapper;

import com.monetra.monetra.settlement.domain.model.SettlementCategory;
import com.monetra.monetra.settlement.domain.model.SettlementCategoryDescription;
import com.monetra.monetra.settlement.domain.model.SettlementCategoryIcon;
import com.monetra.monetra.settlement.domain.model.SettlementCategoryId;
import com.monetra.monetra.settlement.domain.model.SettlementCategoryName;
import com.monetra.monetra.settlement.domain.model.SystemSettlementCategory;
import com.monetra.monetra.settlement.infrastructure.persistence.entity.SettlementCategoryEntity;
import com.monetra.monetra.shared.domain.model.UserId;
import org.springframework.stereotype.Component;

/**
 * Maps between the {@link SettlementCategory} aggregate and {@link SettlementCategoryEntity}.
 */
@Component
public class SettlementCategoryEntityMapper {

    /**
     * The code of a system category is not stored: it follows from the id.
     */
    public SettlementCategory toDomain(SettlementCategoryEntity entity) {
        SettlementCategoryId id = new SettlementCategoryId(entity.getId());
        return SettlementCategory.restore(
                id,
                entity.getUserId() == null ? null : new UserId(entity.getUserId()),
                SystemSettlementCategory.fromId(id),
                new SettlementCategoryName(entity.getName()),
                entity.getDescription() == null ? null : new SettlementCategoryDescription(entity.getDescription()),
                new SettlementCategoryIcon(entity.getIcon()));
    }

    /**
     * Creates a new entity for an aggregate that is not stored yet.
     */
    public SettlementCategoryEntity toNewEntity(SettlementCategory settlementCategory) {
        SettlementCategoryEntity entity = new SettlementCategoryEntity(
                settlementCategory.id().value(),
                settlementCategory.ownerId().map(UserId::value).orElse(null));
        copyToEntity(settlementCategory, entity);
        return entity;
    }

    /**
     * Copies the changeable aggregate state onto a new or managed entity.
     * Id, owner and version are not touched.
     */
    public void copyToEntity(SettlementCategory settlementCategory, SettlementCategoryEntity entity) {
        entity.setName(settlementCategory.name().value());
        entity.setDescription(settlementCategory.description().map(SettlementCategoryDescription::value).orElse(null));
        entity.setIcon(settlementCategory.icon().value());
    }
}
