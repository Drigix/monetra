package com.monetra.monetra.investment.domain.model;

import com.monetra.monetra.investment.domain.exception.InvestmentAmountNotPositiveException;
import com.monetra.monetra.shared.domain.exception.CurrencyMismatchException;
import com.monetra.monetra.shared.domain.model.Currency;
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
 * <p>
 * Two currencies are involved: the purchase value is in the investment currency (what the user paid,
 * e.g. PLN), the prices are in the price currency, the currency the asset is quoted in (e.g. USD for
 * a US stock). Both prices are in the same currency, so their ratio has no currency and the current value
 * stays in the investment currency. Exchange rate changes are not included: the value follows only
 * the price of the asset.
 *
 * @param averagePurchasePrice in the price currency
 * @param lastQuote            latest known unit price in the price currency, may be {@code null}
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
        if (lastQuote != null && lastQuote.currency() != averagePurchasePrice.currency()) {
            throw new CurrencyMismatchException(averagePurchasePrice.currency(), lastQuote.currency());
        }
    }

    public static MarketValuation of(Money purchaseValue, UnitPrice averagePurchasePrice, PriceSource priceSource) {
        return new MarketValuation(purchaseValue, averagePurchasePrice, priceSource, null);
    }

    /**
     * Currency the asset is quoted in; set by the average purchase price, every quote must be in it.
     */
    public Currency priceCurrency() {
        return averagePurchasePrice.currency();
    }

    @Override
    public ValuationKind kind() {
        return ValuationKind.MARKET;
    }

    public Optional<PriceQuote> latestQuote() {
        return Optional.ofNullable(lastQuote);
    }

    /**
     * Value from the latest quote; when the price currency differs from the investment currency
     * the value is corrected by the fixed adjustment.
     */
    public Money currentValue(ForeignPriceAdjustment adjustment) {
        if (lastQuote == null) {
            return purchaseValue;
        }
        BigDecimal value = purchaseValue.amount().multiply(lastQuote.unitPrice().amount());
        if (isQuotedInForeignCurrency()) {
            value = value.multiply(adjustment.factor());
        }
        return Money.of(value.divide(averagePurchasePrice.amount(), Money.SCALE, RoundingMode.HALF_EVEN),
                purchaseValue.currency());
    }

    public boolean isQuotedInForeignCurrency() {
        return priceCurrency() != purchaseValue.currency();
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
