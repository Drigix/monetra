package com.monetra.monetra.investment.application.port.in;

import com.monetra.monetra.investment.domain.model.InvestmentId;
import com.monetra.monetra.shared.domain.model.Money;
import com.monetra.monetra.shared.domain.model.UserId;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Sells the whole investment. The purchase value is taken from the stored investment, never from the request.
 *
 * @param saleValue what the user received for the whole position, in the investment currency
 */
public record SellInvestmentCommand(UserId ownerId,
                                    InvestmentId investmentId,
                                    Money saleValue,
                                    LocalDate saleDate) {

    public SellInvestmentCommand {
        Objects.requireNonNull(ownerId, "ownerId");
        Objects.requireNonNull(investmentId, "investmentId");
        Objects.requireNonNull(saleValue, "saleValue");
        Objects.requireNonNull(saleDate, "saleDate");
    }
}
