package com.monetra.monetra.investment.application.port.in;

import com.monetra.monetra.investment.domain.model.InvestmentDescription;
import com.monetra.monetra.investment.domain.model.InvestmentType;
import com.monetra.monetra.investment.domain.model.Valuation;
import com.monetra.monetra.shared.domain.model.ExternalLink;
import com.monetra.monetra.shared.domain.model.UserId;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Creates a new investment. The valuation must match the type (checked by the aggregate).
 *
 * @param link optional, may be {@code null}
 */
public record OpenInvestmentCommand(UserId ownerId,
                                    InvestmentType type,
                                    InvestmentDescription description,
                                    ExternalLink link,
                                    LocalDate purchaseDate,
                                    Valuation valuation) {

    public OpenInvestmentCommand {
        Objects.requireNonNull(ownerId, "ownerId");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(description, "description");
        Objects.requireNonNull(purchaseDate, "purchaseDate");
        Objects.requireNonNull(valuation, "valuation");
    }
}
