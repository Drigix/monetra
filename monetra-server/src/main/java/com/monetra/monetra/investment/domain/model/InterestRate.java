package com.monetra.monetra.investment.domain.model;

import com.monetra.monetra.shared.domain.exception.DomainValidationException;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Yearly interest rate in percent, e.g. {@code 6.8} for 6.8% a year. Kept with scale 4, between 0 and 100.
 */
public record InterestRate(BigDecimal percent) {

    public static final int SCALE = 4;
    private static final BigDecimal MAX = BigDecimal.valueOf(100);

    public InterestRate {
        if (percent == null) {
            throw new DomainValidationException("investment.interest-rate.blank", "Interest rate must not be blank");
        }
        percent = percent.setScale(SCALE, RoundingMode.HALF_EVEN);
        if (percent.signum() < 0 || percent.compareTo(MAX) > 0) {
            throw new DomainValidationException("investment.interest-rate.range",
                    "Interest rate must be between 0 and 100 percent");
        }
    }

    public static InterestRate of(String percent) {
        try {
            return new InterestRate(new BigDecimal(percent));
        } catch (NumberFormatException | NullPointerException ex) {
            throw new DomainValidationException("investment.interest-rate.invalid", "Interest rate must be a valid number");
        }
    }

    /**
     * The rate as a fraction, e.g. {@code 0.068} for 6.8%.
     */
    public BigDecimal asFraction() {
        return percent.movePointLeft(2);
    }

    @Override
    public String toString() {
        return percent.stripTrailingZeros().toPlainString() + "%";
    }
}
