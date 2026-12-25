package com.monetra.monetra.investment.application.port.in;

import com.monetra.monetra.investment.domain.model.InvestmentId;
import com.monetra.monetra.shared.domain.model.Currency;
import com.monetra.monetra.shared.domain.model.UserId;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Sets the current unit price of an investment whose price is typed in by the user.
 *
 * @param currency currency of the price, may be {@code null}: then the price currency of the investment
 */
public record SetManualPriceCommand(UserId ownerId, InvestmentId investmentId, BigDecimal unitPrice, Currency currency) {

    public SetManualPriceCommand {
        Objects.requireNonNull(ownerId, "ownerId");
        Objects.requireNonNull(investmentId, "investmentId");
        Objects.requireNonNull(unitPrice, "unitPrice");
    }
}
