package com.monetra.monetra.investment.domain.model;

import com.monetra.monetra.investment.domain.exception.InvestmentAmountNotPositiveException;
import com.monetra.monetra.shared.domain.model.Money;

import java.util.Objects;

/**
 * Valuation of cash kept aside: the value is the amount itself, without any return.
 */
public record NominalValuation(Money amount) implements Valuation {

    public NominalValuation {
        Objects.requireNonNull(amount, "amount");
        if (!amount.isPositive()) {
            throw new InvestmentAmountNotPositiveException("amount");
        }
    }

    @Override
    public ValuationKind kind() {
        return ValuationKind.NOMINAL;
    }

    @Override
    public Money purchaseValue() {
        return amount;
    }
}
