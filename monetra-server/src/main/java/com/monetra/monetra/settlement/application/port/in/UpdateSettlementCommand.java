package com.monetra.monetra.settlement.application.port.in;

import com.monetra.monetra.settlement.domain.model.SettlementCategoryId;
import com.monetra.monetra.settlement.domain.model.SettlementDescription;
import com.monetra.monetra.settlement.domain.model.SettlementId;
import com.monetra.monetra.shared.domain.model.ExternalLink;
import com.monetra.monetra.shared.domain.model.Money;
import com.monetra.monetra.shared.domain.model.MonthRange;
import com.monetra.monetra.shared.domain.model.UserId;

import java.util.Objects;

/**
 * Changes a settlement entry or its whole series. The type (income / expense) cannot be changed.
 * <ul>
 *     <li>{@link UpdateScope#SINGLE}: the entry gets the new values; {@code range.from()} is its new month.</li>
 *     <li>{@link UpdateScope#SERIES}: existing entries of the series inside {@code range} get the new description,
 *     link and amount, missing months of {@code range} are created (old {@code updateAllRecords} behaviour).</li>
 * </ul>
 *
 * @param categoryId optional, {@code null} clears the category
 * @param link       optional, may be {@code null}
 */
public record UpdateSettlementCommand(UserId ownerId,
                                      SettlementId settlementId,
                                      UpdateScope scope,
                                      MonthRange range,
                                      SettlementCategoryId categoryId,
                                      SettlementDescription description,
                                      ExternalLink link,
                                      Money amount) {

    public UpdateSettlementCommand {
        Objects.requireNonNull(ownerId, "ownerId");
        Objects.requireNonNull(settlementId, "settlementId");
        Objects.requireNonNull(scope, "scope");
        Objects.requireNonNull(range, "range");
        Objects.requireNonNull(description, "description");
        Objects.requireNonNull(amount, "amount");
    }
}
