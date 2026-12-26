package com.monetra.monetra.settlement.infrastructure.persistence.mapper;

import com.monetra.monetra.settlement.domain.model.Settlement;
import com.monetra.monetra.settlement.domain.model.SettlementCategoryId;
import com.monetra.monetra.settlement.domain.model.SettlementDescription;
import com.monetra.monetra.settlement.domain.model.SettlementId;
import com.monetra.monetra.settlement.domain.model.SettlementSeriesId;
import com.monetra.monetra.settlement.domain.model.SettlementSource;
import com.monetra.monetra.settlement.infrastructure.persistence.entity.SettlementEntity;
import com.monetra.monetra.shared.domain.model.ExternalLink;
import com.monetra.monetra.shared.domain.model.Money;
import com.monetra.monetra.shared.domain.model.UserId;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.YearMonth;

/**
 * Maps between the {@link Settlement} aggregate and {@link SettlementEntity}.
 * Written by hand because the aggregate is built through factory methods and value objects.
 */
@Component
public class SettlementEntityMapper {

    public Settlement toDomain(SettlementEntity entity) {
        return Settlement.restore(
                new SettlementId(entity.getId()),
                new UserId(entity.getUserId()),
                entity.getSeriesId() == null ? null : new SettlementSeriesId(entity.getSeriesId()),
                entity.getCategoryId() == null ? null : new SettlementCategoryId(entity.getCategoryId()),
                entity.getType(),
                toYearMonth(entity.getPeriod()),
                new SettlementDescription(entity.getDescription()),
                ExternalLink.ofNullable(entity.getLinkUrl()),
                Money.of(entity.getAmount(), entity.getCurrency()),
                new SettlementSource(entity.getOrigin(), entity.getOriginRef()),
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }

    /**
     * Creates a new entity for an aggregate that is not stored yet.
     */
    public SettlementEntity toNewEntity(Settlement settlement) {
        SettlementEntity entity = new SettlementEntity(settlement.id().value(), settlement.ownerId().value());
        entity.setOrigin(settlement.source().origin());
        entity.setOriginRef(settlement.source().reference());
        entity.setCreatedAt(settlement.createdAt());
        copyToEntity(settlement, entity);
        return entity;
    }

    /**
     * Copies the changeable aggregate state onto a new or managed entity.
     * Id, owner, origin, creation time and version are not touched.
     */
    public void copyToEntity(Settlement settlement, SettlementEntity entity) {
        entity.setSeriesId(settlement.seriesId().map(SettlementSeriesId::value).orElse(null));
        entity.setCategoryId(settlement.categoryId().map(SettlementCategoryId::value).orElse(null));
        entity.setType(settlement.type());
        entity.setPeriod(toDate(settlement.period()));
        entity.setDescription(settlement.description().value());
        entity.setLinkUrl(settlement.link().map(ExternalLink::value).orElse(null));
        entity.setAmount(settlement.amount().amount());
        entity.setCurrency(settlement.amount().currency());
        entity.setUpdatedAt(settlement.updatedAt());
    }

    public static LocalDate toDate(YearMonth month) {
        return month.atDay(1);
    }

    public static YearMonth toYearMonth(LocalDate date) {
        return YearMonth.from(date);
    }
}
