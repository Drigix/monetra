package com.monetra.monetra.investment.domain.event;

import com.monetra.monetra.shared.domain.model.Money;
import com.monetra.monetra.shared.domain.model.UserId;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * Published after an investment was sold. The settlement module records the realized result
 * as an income (profit) or an expense (loss), once per {@code saleId}.
 * <p>
 * Uses only plain and shared types, so listeners in other modules do not depend on the investment domain model.
 *
 * @param investmentType name of the {@code InvestmentType}, e.g. {@code STOCK}
 * @param link           optional, may be {@code null}
 */
public record InvestmentSold(UUID saleId,
                             UserId ownerId,
                             UUID investmentId,
                             String investmentType,
                             String description,
                             String link,
                             LocalDate saleDate,
                             Money purchaseValue,
                             Money saleValue) {

    public InvestmentSold {
        Objects.requireNonNull(saleId, "saleId");
        Objects.requireNonNull(ownerId, "ownerId");
        Objects.requireNonNull(investmentId, "investmentId");
        Objects.requireNonNull(investmentType, "investmentType");
        Objects.requireNonNull(description, "description");
        Objects.requireNonNull(saleDate, "saleDate");
        Objects.requireNonNull(purchaseValue, "purchaseValue");
        Objects.requireNonNull(saleValue, "saleValue");
    }
}
