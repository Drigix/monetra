package com.monetra.monetra.settlement.application.port.in;

import com.monetra.monetra.settlement.domain.model.SettlementCategoryId;
import com.monetra.monetra.settlement.domain.model.SettlementDescription;
import com.monetra.monetra.settlement.domain.model.SettlementType;
import com.monetra.monetra.shared.domain.model.ExternalLink;
import com.monetra.monetra.shared.domain.model.Money;
import com.monetra.monetra.shared.domain.model.MonthRange;
import com.monetra.monetra.shared.domain.model.UserId;

import java.util.Objects;

/**
 * Records an income or expense for every month of {@code range}. A range longer than one month creates a series.
 *
 * @param categoryId optional, may be {@code null}
 * @param link       optional, may be {@code null}
 */
public record RecordSettlementCommand(UserId ownerId,
                                      SettlementType type,
                                      MonthRange range,
                                      SettlementCategoryId categoryId,
                                      SettlementDescription description,
                                      ExternalLink link,
                                      Money amount) {

    public RecordSettlementCommand {
        Objects.requireNonNull(ownerId, "ownerId");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(range, "range");
        Objects.requireNonNull(description, "description");
        Objects.requireNonNull(amount, "amount");
    }
}
