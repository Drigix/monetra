package com.monetra.monetra.investment.api.dto;

import com.monetra.monetra.investment.domain.model.CapitalizationPeriod;
import com.monetra.monetra.investment.domain.model.InvestmentType;
import com.monetra.monetra.investment.domain.model.PriceSourceKind;
import com.monetra.monetra.investment.domain.model.ValuationKind;
import com.monetra.monetra.shared.domain.model.Currency;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/**
 * An investment with its value on {@code valuedAt}. Fields of other valuation kinds are {@code null}.
 *
 * @param profitPercent unrealized result in percent of the purchase value, e.g. {@code 12.50}
 * @param sellable      {@code true} for market-valued types (stocks, crypto, gold, silver)
 * @param priceCurrency market only: currency of the average purchase price and of the last unit price
 */
public record InvestmentResponse(String id,
                                 InvestmentType type,
                                 ValuationKind valuationKind,
                                 String description,
                                 String linkUrl,
                                 LocalDate purchaseDate,
                                 Currency currency,
                                 LocalDate valuedAt,
                                 BigDecimal purchaseValue,
                                 BigDecimal currentValue,
                                 BigDecimal profit,
                                 BigDecimal profitPercent,
                                 boolean sellable,
                                 BigDecimal averagePurchasePrice,
                                 Currency priceCurrency,
                                 PriceSourceKind priceSource,
                                 String instrumentCode,
                                 String priceRefreshUrl,
                                 BigDecimal lastUnitPrice,
                                 Instant lastQuotedAt,
                                 BigDecimal annualRate,
                                 CapitalizationPeriod capitalization,
                                 LocalDate maturityDate) {
}
