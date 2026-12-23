package com.monetra.monetra.investment.application.query;

import com.monetra.monetra.shared.domain.model.Currency;

import java.math.BigDecimal;
import java.time.YearMonth;

/**
 * Read model: sums of the sales of one month in one currency.
 *
 * @param profit {@code saleValue - purchaseValue}
 */
public record MonthlyInvestmentSaleSummary(YearMonth period,
                                           Currency currency,
                                           long count,
                                           BigDecimal purchaseValue,
                                           BigDecimal saleValue,
                                           BigDecimal profit) {

    /** Builds the summary from the totals; a month without sales has zero totals. */
    public static MonthlyInvestmentSaleSummary of(YearMonth period, Currency currency, long count,
                                                  BigDecimal purchaseValue, BigDecimal saleValue) {
        BigDecimal purchase = SummaryAmounts.amount(purchaseValue);
        BigDecimal sale = SummaryAmounts.amount(saleValue);
        return new MonthlyInvestmentSaleSummary(period, currency, count, purchase, sale, sale.subtract(purchase));
    }
}
