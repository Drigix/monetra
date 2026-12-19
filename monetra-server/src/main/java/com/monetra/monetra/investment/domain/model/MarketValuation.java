package com.monetra.monetra.investment.domain.model;

import com.monetra.monetra.investment.domain.exception.InvestmentAmountNotPositiveException;
import com.monetra.monetra.shared.domain.exception.CurrencyMismatchException;
import com.monetra.monetra.shared.domain.model.Money;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;
import java.util.Optional;

/**
 * Valuation of an asset with a market price (stocks, crypto, gold, silver), based on the purchase value
 * and the average purchase unit price, as in the old application:
 * <pre>current value = purchase value * latest unit price / average purchase unit price</pre>
 * Without a quote yet, the current value equals the purchase value.
 *
 * @param lastQuote latest known unit price, may be {@code null}
 */
public record MarketValuation(Money purchaseValue,
                              UnitPrice averagePurchasePrice,
                              PriceSource priceSource,
                              PriceQuote lastQuote) implements Valuation {

    public MarketValuation {
        Objects.requireNonNull(purchaseValue, "purchaseValue");
        Objects.requireNonNull(averagePurchasePrice, "averagePurchasePrice");
        Objects.requireNonNull(priceSource, "priceSource");
        if (!purchaseValue.isPositive()) {
            throw new InvestmentAmountNotPositiveException("purchase value");
        }
        if (averagePurchasePrice.currency() != purchaseValue.currency()) {
            throw new CurrencyMismatchException(purchaseValue.currency(), averagePurchasePrice.currency());
        }
        if (lastQuote != null && lastQuote.currency() != purchaseValue.currency()) {
            throw new CurrencyMismatchException(purchaseValue.currency(), lastQuote.currency());
        }
    }

    public static MarketValuation of(Money purchaseValue, UnitPrice averagePurchasePrice, PriceSource priceSource) {
        return new MarketValuation(purchaseValue, averagePurchasePrice, priceSource, null);
    }

    @Override
    public ValuationKind kind() {
        return ValuationKind.MARKET;
    }

    public Optional<PriceQuote> latestQuote() {
        return Optional.ofNullable(lastQuote);
    }

    public Money currentValue() {
        if (lastQuote == null) {
            return purchaseValue;
        }
        BigDecimal value = purchaseValue.amount()
                .multiply(lastQuote.unitPrice().amount())
                .divide(averagePurchasePrice.amount(), Money.SCALE, RoundingMode.HALF_EVEN);
        return Money.of(value, purchaseValue.currency());
    }

    MarketValuation withPosition(Money newPurchaseValue, UnitPrice newAveragePurchasePrice) {
        return new MarketValuation(newPurchaseValue, newAveragePurchasePrice, priceSource, lastQuote);
    }

    MarketValuation withQuote(PriceQuote quote) {
        return new MarketValuation(purchaseValue, averagePurchasePrice, priceSource, quote);
    }

    MarketValuation withPriceSource(PriceSource newPriceSource) {
        return new MarketValuation(purchaseValue, averagePurchasePrice, newPriceSource, lastQuote);
    }
}
