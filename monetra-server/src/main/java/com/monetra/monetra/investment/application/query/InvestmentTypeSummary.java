package com.monetra.monetra.investment.application.query;

import com.monetra.monetra.investment.domain.model.InvestmentType;
import com.monetra.monetra.shared.domain.model.Currency;

import java.math.BigDecimal;

/**
 * Read model: purchase and current value of the active investments of one type in one currency.
 *
 * @param profit        {@code currentValue - purchaseValue}
 * @param profitPercent profit in percent of the purchase value, e.g. {@code 12.50}
 */
public record InvestmentTypeSummary(InvestmentType type,
                                    Currency currency,
                                    long count,
                                    BigDecimal purchaseValue,
                                    BigDecimal currentValue,
                                    BigDecimal profit,
                                    BigDecimal profitPercent) {

    /** Rounds the sums and calculates the profit. */
    public static InvestmentTypeSummary of(InvestmentType type, Currency currency, long count,
                                           BigDecimal purchaseValue, BigDecimal currentValue) {
        BigDecimal purchase = SummaryAmounts.amount(purchaseValue);
        BigDecimal current = SummaryAmounts.amount(currentValue);
        BigDecimal profit = current.subtract(purchase);
        return new InvestmentTypeSummary(type, currency, count, purchase, current, profit,
                SummaryAmounts.percent(profit, purchase));
    }
}
