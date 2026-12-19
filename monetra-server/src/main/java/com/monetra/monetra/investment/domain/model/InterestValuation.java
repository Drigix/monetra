package com.monetra.monetra.investment.domain.model;

import com.monetra.monetra.investment.domain.exception.InvestmentAmountNotPositiveException;
import com.monetra.monetra.shared.domain.model.Money;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Valuation of a fixed-term investment (bonds, deposits): principal with a yearly interest rate,
 * capitalized every {@link CapitalizationPeriod} until the maturity date.
 */
public record InterestValuation(Money principal,
                                InterestRate annualRate,
                                CapitalizationPeriod capitalization,
                                LocalDate maturityDate) implements Valuation {

    public InterestValuation {
        Objects.requireNonNull(principal, "principal");
        Objects.requireNonNull(annualRate, "annualRate");
        Objects.requireNonNull(capitalization, "capitalization");
        Objects.requireNonNull(maturityDate, "maturityDate");
        if (!principal.isPositive()) {
            throw new InvestmentAmountNotPositiveException("principal");
        }
    }

    @Override
    public ValuationKind kind() {
        return ValuationKind.INTEREST;
    }

    @Override
    public Money purchaseValue() {
        return principal;
    }
}
