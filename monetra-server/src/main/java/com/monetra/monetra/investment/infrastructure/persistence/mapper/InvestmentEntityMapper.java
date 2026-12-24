package com.monetra.monetra.investment.infrastructure.persistence.mapper;

import com.monetra.monetra.investment.domain.model.InstrumentPriceSource;
import com.monetra.monetra.investment.domain.model.InterestRate;
import com.monetra.monetra.investment.domain.model.InterestValuation;
import com.monetra.monetra.investment.domain.model.Investment;
import com.monetra.monetra.investment.domain.model.InvestmentDescription;
import com.monetra.monetra.investment.domain.model.InvestmentId;
import com.monetra.monetra.investment.domain.model.LinkPriceSource;
import com.monetra.monetra.investment.domain.model.ManualPriceSource;
import com.monetra.monetra.investment.domain.model.MarketValuation;
import com.monetra.monetra.investment.domain.model.NominalValuation;
import com.monetra.monetra.investment.domain.model.PriceQuote;
import com.monetra.monetra.investment.domain.model.PriceRefreshUrl;
import com.monetra.monetra.investment.domain.model.PriceSource;
import com.monetra.monetra.investment.domain.model.UnitPrice;
import com.monetra.monetra.investment.domain.model.Valuation;
import com.monetra.monetra.investment.infrastructure.persistence.entity.InvestmentEntity;
import com.monetra.monetra.shared.domain.model.Currency;
import com.monetra.monetra.shared.domain.model.ExternalLink;
import com.monetra.monetra.shared.domain.model.InstrumentCode;
import com.monetra.monetra.shared.domain.model.Money;
import com.monetra.monetra.shared.domain.model.UserId;
import org.springframework.stereotype.Component;

/**
 * Maps between the {@link Investment} aggregate and {@link InvestmentEntity}.
 * Written by hand because the valuation is a sealed hierarchy stored in nullable columns of one table.
 */
@Component
public class InvestmentEntityMapper {

    public Investment toDomain(InvestmentEntity entity) {
        return Investment.restore(
                new InvestmentId(entity.getId()),
                new UserId(entity.getUserId()),
                entity.getType(),
                new InvestmentDescription(entity.getDescription()),
                ExternalLink.ofNullable(entity.getLinkUrl()),
                entity.getPurchaseDate(),
                toValuation(entity),
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }

    /**
     * Creates a new entity for an aggregate that is not stored yet.
     */
    public InvestmentEntity toNewEntity(Investment investment) {
        InvestmentEntity entity = new InvestmentEntity(investment.id().value(), investment.ownerId().value());
        entity.setType(investment.type());
        entity.setCurrency(investment.currency());
        entity.setCreatedAt(investment.createdAt());
        copyToEntity(investment, entity);
        return entity;
    }

    /**
     * Copies the changeable aggregate state onto a new or managed entity.
     * Id, owner, type, currency, creation time and version are not touched.
     * Columns of other valuation kinds are cleared, e.g. after an instrument is detached.
     */
    public void copyToEntity(Investment investment, InvestmentEntity entity) {
        entity.setDescription(investment.description().value());
        entity.setLinkUrl(investment.link().map(ExternalLink::value).orElse(null));
        entity.setPurchaseDate(investment.purchaseDate());
        entity.setUpdatedAt(investment.updatedAt());
        clearValuation(entity);
        Valuation valuation = investment.valuation();
        entity.setPurchaseValue(valuation.purchaseValue().amount());
        switch (valuation) {
            case MarketValuation market -> copyMarket(market, entity);
            case InterestValuation interest -> {
                entity.setAnnualRate(interest.annualRate().percent());
                entity.setCapitalization(interest.capitalization());
                entity.setMaturityDate(interest.maturityDate());
            }
            case NominalValuation ignored -> {
                // the purchase value is the whole valuation
            }
        }
    }

    private static void copyMarket(MarketValuation market, InvestmentEntity entity) {
        entity.setAveragePurchasePrice(market.averagePurchasePrice().amount());
        entity.setPriceCurrency(market.priceCurrency());
        entity.setPriceSource(market.priceSource().kind());
        switch (market.priceSource()) {
            case InstrumentPriceSource source -> entity.setInstrumentCode(source.code().value());
            case LinkPriceSource source -> entity.setPriceRefreshUrl(source.url().value());
            case ManualPriceSource ignored -> {
                // no extra column
            }
        }
        market.latestQuote().ifPresent(quote -> {
            entity.setLastUnitPrice(quote.unitPrice().amount());
            entity.setLastQuotedAt(quote.quotedAt());
        });
    }

    private static void clearValuation(InvestmentEntity entity) {
        entity.setAveragePurchasePrice(null);
        entity.setPriceCurrency(null);
        entity.setPriceSource(null);
        entity.setInstrumentCode(null);
        entity.setPriceRefreshUrl(null);
        entity.setLastUnitPrice(null);
        entity.setLastQuotedAt(null);
        entity.setAnnualRate(null);
        entity.setCapitalization(null);
        entity.setMaturityDate(null);
    }

    private static Valuation toValuation(InvestmentEntity entity) {
        Currency currency = entity.getCurrency();
        Money purchaseValue = Money.of(entity.getPurchaseValue(), currency);
        return switch (entity.getType().valuationKind()) {
            case MARKET -> new MarketValuation(
                    purchaseValue,
                    UnitPrice.of(entity.getAveragePurchasePrice(), entity.getPriceCurrency()),
                    toPriceSource(entity),
                    entity.getLastUnitPrice() == null
                            ? null
                            : new PriceQuote(UnitPrice.of(entity.getLastUnitPrice(), entity.getPriceCurrency()),
                            entity.getLastQuotedAt()));
            case INTEREST -> new InterestValuation(
                    purchaseValue,
                    new InterestRate(entity.getAnnualRate()),
                    entity.getCapitalization(),
                    entity.getMaturityDate());
            case NOMINAL -> new NominalValuation(purchaseValue);
        };
    }

    private static PriceSource toPriceSource(InvestmentEntity entity) {
        return switch (entity.getPriceSource()) {
            case INSTRUMENT -> new InstrumentPriceSource(new InstrumentCode(entity.getInstrumentCode()));
            case LINK -> new LinkPriceSource(new PriceRefreshUrl(entity.getPriceRefreshUrl()));
            case MANUAL -> ManualPriceSource.instance();
        };
    }
}
