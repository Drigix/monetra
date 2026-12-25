package com.monetra.monetra.settlement.application.query;

import com.monetra.monetra.settlement.domain.model.Settlement;
import com.monetra.monetra.settlement.domain.model.SettlementCategoryId;
import com.monetra.monetra.settlement.domain.model.SettlementOrigin;
import com.monetra.monetra.settlement.domain.model.SettlementSeriesId;
import com.monetra.monetra.settlement.domain.model.SettlementType;
import com.monetra.monetra.shared.domain.model.Currency;
import com.monetra.monetra.shared.domain.model.ExternalLink;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.UUID;

/**
 * Read model of one settlement entry, returned by the use cases.
 *
 * @param seriesId   {@code null} for a single-month entry
 * @param categoryId {@code null} when no category was chosen
 * @param link       {@code null} when not set
 */
public record SettlementView(UUID id,
                             UUID seriesId,
                             UUID categoryId,
                             SettlementType type,
                             YearMonth period,
                             String description,
                             String link,
                             BigDecimal amount,
                             Currency currency,
                             SettlementOrigin origin,
                             boolean editable) {

    public static SettlementView from(Settlement settlement) {
        return new SettlementView(
                settlement.id().value(),
                settlement.seriesId().map(SettlementSeriesId::value).orElse(null),
                settlement.categoryId().map(SettlementCategoryId::value).orElse(null),
                settlement.type(),
                settlement.period(),
                settlement.description().value(),
                settlement.link().map(ExternalLink::value).orElse(null),
                settlement.amount().amount(),
                settlement.amount().currency(),
                settlement.source().origin(),
                settlement.isEditable());
    }
}
