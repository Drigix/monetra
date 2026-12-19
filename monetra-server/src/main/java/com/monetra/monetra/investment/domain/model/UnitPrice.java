package com.monetra.monetra.investment.domain.model;

import com.monetra.monetra.investment.domain.exception.InvestmentAmountNotPositiveException;
import com.monetra.monetra.shared.domain.exception.DomainValidationException;
import com.monetra.monetra.shared.domain.model.Currency;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Price of one unit of an asset (one share, one coin, one ounce, one token), always greater than zero.
 * Kept with scale 8, unlike {@link com.monetra.monetra.shared.domain.model.Money}, so cheap crypto tokens
 * keep their precision.
 */
public record UnitPrice(BigDecimal amount, Currency currency) {

    public static final int SCALE = 8;

    public UnitPrice {
        Objects.requireNonNull(currency, "currency");
        if (amount == null) {
            throw new DomainValidationException("investment.unit-price.blank", "Unit price must not be blank");
        }
        amount = amount.setScale(SCALE, RoundingMode.HALF_EVEN);
        if (amount.signum() <= 0) {
            throw new InvestmentAmountNotPositiveException("unit price");
        }
    }

    public static UnitPrice of(BigDecimal amount, Currency currency) {
        return new UnitPrice(amount, currency);
    }

    public static UnitPrice of(String amount, Currency currency) {
        try {
            return new UnitPrice(new BigDecimal(amount), currency);
        } catch (NumberFormatException | NullPointerException ex) {
            throw new DomainValidationException("investment.unit-price.invalid", "Unit price must be a valid number");
        }
    }

    @Override
    public String toString() {
        return amount.stripTrailingZeros().toPlainString() + " " + currency;
    }
}
