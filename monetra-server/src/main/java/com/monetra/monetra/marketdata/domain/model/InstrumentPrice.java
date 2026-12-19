package com.monetra.monetra.marketdata.domain.model;

import com.monetra.monetra.marketdata.domain.exception.InstrumentPriceNotPositiveException;
import com.monetra.monetra.shared.domain.exception.DomainValidationException;
import com.monetra.monetra.shared.domain.model.Currency;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Price of one unit of an instrument (one share, one coin), always greater than zero.
 * Kept with scale 8, like {@code UnitPrice} in the investment module, so cheap tokens keep their precision.
 */
public record InstrumentPrice(BigDecimal amount, Currency currency) {

    public static final int SCALE = 8;

    public InstrumentPrice {
        Objects.requireNonNull(currency, "currency");
        if (amount == null) {
            throw new DomainValidationException("instrument.price.blank", "Instrument price must not be blank");
        }
        amount = amount.setScale(SCALE, RoundingMode.HALF_EVEN);
        if (amount.signum() <= 0) {
            throw new InstrumentPriceNotPositiveException();
        }
    }

    public static InstrumentPrice of(BigDecimal amount, Currency currency) {
        return new InstrumentPrice(amount, currency);
    }

    public static InstrumentPrice of(String amount, Currency currency) {
        try {
            return new InstrumentPrice(new BigDecimal(amount), currency);
        } catch (NumberFormatException | NullPointerException ex) {
            throw new DomainValidationException("instrument.price.invalid", "Instrument price must be a valid number");
        }
    }

    @Override
    public String toString() {
        return amount.stripTrailingZeros().toPlainString() + " " + currency;
    }
}
