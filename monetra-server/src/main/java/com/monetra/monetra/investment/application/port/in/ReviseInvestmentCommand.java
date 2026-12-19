package com.monetra.monetra.investment.application.port.in;

import com.monetra.monetra.investment.domain.model.InvestmentDescription;
import com.monetra.monetra.investment.domain.model.InvestmentId;
import com.monetra.monetra.investment.domain.model.Valuation;
import com.monetra.monetra.shared.domain.model.ExternalLink;
import com.monetra.monetra.shared.domain.model.UserId;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Edits an investment. The type cannot be changed, and {@code valuation} must be of the same kind,
 * currency and price source as the stored one; an instrument code must stay the same.
 * The latest quote of a market valuation is kept, whatever the command holds.
 *
 * @param link optional, may be {@code null}
 */
public record ReviseInvestmentCommand(UserId ownerId,
                                      InvestmentId investmentId,
                                      InvestmentDescription description,
                                      ExternalLink link,
                                      LocalDate purchaseDate,
                                      Valuation valuation) {

    public ReviseInvestmentCommand {
        Objects.requireNonNull(ownerId, "ownerId");
        Objects.requireNonNull(investmentId, "investmentId");
        Objects.requireNonNull(description, "description");
        Objects.requireNonNull(purchaseDate, "purchaseDate");
        Objects.requireNonNull(valuation, "valuation");
    }
}
