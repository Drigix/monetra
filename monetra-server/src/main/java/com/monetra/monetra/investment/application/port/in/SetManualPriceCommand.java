package com.monetra.monetra.investment.application.port.in;

import com.monetra.monetra.investment.domain.model.InvestmentId;
import com.monetra.monetra.investment.domain.model.UnitPrice;
import com.monetra.monetra.shared.domain.model.UserId;

import java.util.Objects;

/**
 * Sets the current unit price of an investment whose price is typed in by the user.
 */
public record SetManualPriceCommand(UserId ownerId, InvestmentId investmentId, UnitPrice unitPrice) {

    public SetManualPriceCommand {
        Objects.requireNonNull(ownerId, "ownerId");
        Objects.requireNonNull(investmentId, "investmentId");
        Objects.requireNonNull(unitPrice, "unitPrice");
    }
}
