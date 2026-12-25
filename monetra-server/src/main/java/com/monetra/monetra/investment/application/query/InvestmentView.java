package com.monetra.monetra.investment.application.query;

import com.monetra.monetra.investment.domain.model.CapitalizationPeriod;
import com.monetra.monetra.investment.domain.model.ForeignPriceAdjustment;
import com.monetra.monetra.investment.domain.model.InstrumentPriceSource;
import com.monetra.monetra.investment.domain.model.InterestValuation;
import com.monetra.monetra.investment.domain.model.Investment;
import com.monetra.monetra.investment.domain.model.InvestmentType;
import com.monetra.monetra.investment.domain.model.InvestmentValue;
import com.monetra.monetra.investment.domain.model.LinkPriceSource;
import com.monetra.monetra.investment.domain.model.ManualPriceSource;
import com.monetra.monetra.investment.domain.model.MarketValuation;
import com.monetra.monetra.investment.domain.model.NominalValuation;
import com.monetra.monetra.investment.domain.model.PriceSourceKind;
import com.monetra.monetra.investment.domain.model.ValuationKind;
import com.monetra.monetra.shared.domain.model.Currency;
import com.monetra.monetra.shared.domain.model.ExternalLink;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Read model of one investment with its value on {@code valuedAt}, returned by the use cases.
 * Fields of other valuation kinds are {@code null}.
 *
 * @param averagePurchasePrice market only, in the price currency
 * @param priceCurrency        market only: currency the asset is quoted in
 * @param priceSource          market only
 * @param instrumentCode       market with an instrument only
 * @param priceRefreshUrl      market with a price link only
 * @param lastUnitPrice        market only, {@code null} until the first quote
 * @param lastQuotedAt         market only, {@code null} until the first quote
 * @param annualRatePercent    interest only
 * @param capitalization       interest only
 * @param maturityDate         interest only
 */
public record InvestmentView(UUID id,
                             InvestmentType type,
                             ValuationKind valuationKind,
                             String description,
                             String link,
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
                             BigDecimal annualRatePercent,
                             CapitalizationPeriod capitalization,
                             LocalDate maturityDate,
                             Instant createdAt,
                             Instant updatedAt) {

    public static InvestmentView from(Investment investment, LocalDate valuedAt, ForeignPriceAdjustment adjustment) {
        InvestmentValue value = investment.valueAt(valuedAt, adjustment);
        Builder b = new Builder();
        switch (investment.valuation()) {
            case MarketValuation market -> {
                b.averagePurchasePrice = market.averagePurchasePrice().amount();
                b.priceCurrency = market.priceCurrency();
                b.priceSource = market.priceSource().kind();
                switch (market.priceSource()) {
                    case InstrumentPriceSource source -> b.instrumentCode = source.code().value();
                    case LinkPriceSource source -> b.priceRefreshUrl = source.url().value();
                    case ManualPriceSource ignored -> {
                        // no extra data
                    }
                }
                market.latestQuote().ifPresent(quote -> {
                    b.lastUnitPrice = quote.unitPrice().amount();
                    b.lastQuotedAt = quote.quotedAt();
                });
            }
            case InterestValuation interest -> {
                b.annualRatePercent = interest.annualRate().percent();
                b.capitalization = interest.capitalization();
                b.maturityDate = interest.maturityDate();
            }
            case NominalValuation ignored -> {
                // no extra data
            }
        }
        return new InvestmentView(
                investment.id().value(),
                investment.type(),
                investment.valuation().kind(),
                investment.description().value(),
                investment.link().map(ExternalLink::value).orElse(null),
                investment.purchaseDate(),
                investment.currency(),
                valuedAt,
                value.purchaseValue().amount(),
                value.currentValue().amount(),
                value.profit().amount(),
                value.profitPercent(),
                investment.isSellable(),
                b.averagePurchasePrice,
                b.priceCurrency,
                b.priceSource,
                b.instrumentCode,
                b.priceRefreshUrl,
                b.lastUnitPrice,
                b.lastQuotedAt,
                b.annualRatePercent,
                b.capitalization,
                b.maturityDate,
                investment.createdAt(),
                investment.updatedAt());
    }

    private static final class Builder {
        private BigDecimal averagePurchasePrice;
        private Currency priceCurrency;
        private PriceSourceKind priceSource;
        private String instrumentCode;
        private String priceRefreshUrl;
        private BigDecimal lastUnitPrice;
        private Instant lastQuotedAt;
        private BigDecimal annualRatePercent;
        private CapitalizationPeriod capitalization;
        private LocalDate maturityDate;
    }
}
