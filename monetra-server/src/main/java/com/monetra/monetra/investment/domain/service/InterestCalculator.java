package com.monetra.monetra.investment.domain.service;

import com.monetra.monetra.investment.domain.model.InterestValuation;
import com.monetra.monetra.shared.domain.model.Money;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.OptionalInt;

/**
 * Calculates the value of a fixed-term investment (bonds, deposits) on a given day, with compound interest:
 * <pre>value = principal * (1 + rate * periodMonths / 12) ^ completedPeriods</pre>
 * Only whole capitalization periods count, and interest stops growing on the maturity date.
 * With {@code AT_MATURITY} capitalization, simple interest for the whole term is added on the maturity date.
 */
public final class InterestCalculator {

    private static final BigDecimal MONTHS_IN_YEAR = BigDecimal.valueOf(12);
    private static final MathContext PRECISION = MathContext.DECIMAL64;

    private InterestCalculator() {
    }

    public static Money valueAt(InterestValuation valuation, LocalDate purchaseDate, LocalDate date) {
        Objects.requireNonNull(valuation, "valuation");
        Objects.requireNonNull(purchaseDate, "purchaseDate");
        Objects.requireNonNull(date, "date");
        Money principal = valuation.principal();
        if (!date.isAfter(purchaseDate)) {
            return principal;
        }
        LocalDate until = date.isAfter(valuation.maturityDate()) ? valuation.maturityDate() : date;
        long elapsedMonths = ChronoUnit.MONTHS.between(purchaseDate, until);

        OptionalInt periodMonths = valuation.capitalization().months();
        if (periodMonths.isEmpty()) {
            if (until.isBefore(valuation.maturityDate())) {
                return principal;
            }
            BigDecimal factor = BigDecimal.ONE.add(valuation.annualRate().asFraction()
                    .multiply(BigDecimal.valueOf(elapsedMonths))
                    .divide(MONTHS_IN_YEAR, PRECISION));
            return scale(principal, factor);
        }

        long completedPeriods = elapsedMonths / periodMonths.getAsInt();
        BigDecimal ratePerPeriod = valuation.annualRate().asFraction()
                .multiply(BigDecimal.valueOf(periodMonths.getAsInt()))
                .divide(MONTHS_IN_YEAR, PRECISION);
        BigDecimal factor = BigDecimal.ONE.add(ratePerPeriod).pow((int) completedPeriods, PRECISION);
        return scale(principal, factor);
    }

    private static Money scale(Money principal, BigDecimal factor) {
        return Money.of(principal.amount().multiply(factor).setScale(Money.SCALE, RoundingMode.HALF_EVEN),
                principal.currency());
    }
}
