package com.monetra.monetra.investment.domain.model;

import com.monetra.monetra.investment.domain.exception.InstrumentMismatchException;
import com.monetra.monetra.investment.domain.exception.InvestmentNotSellableException;
import com.monetra.monetra.investment.domain.exception.MaturityBeforePurchaseException;
import com.monetra.monetra.investment.domain.exception.SaleBeforePurchaseException;
import com.monetra.monetra.investment.domain.exception.SaleValueNegativeException;
import com.monetra.monetra.investment.domain.exception.ValuationMismatchException;
import com.monetra.monetra.investment.domain.service.InterestCalculator;
import com.monetra.monetra.shared.domain.exception.CurrencyMismatchException;
import com.monetra.monetra.shared.domain.model.Currency;
import com.monetra.monetra.shared.domain.model.ExternalLink;
import com.monetra.monetra.shared.domain.model.InstrumentCode;
import com.monetra.monetra.shared.domain.model.Money;
import com.monetra.monetra.shared.domain.model.UserId;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

/**
 * Investment aggregate root (the old {@code SettlementSaving}): one position of a user in one asset.
 * <p>
 * Invariants:
 * <ul>
 *     <li>the type is set on creation and never changes; the {@link Valuation} kind always matches it,</li>
 *     <li>the currency (the currency of the valuation) never changes; every amount is in it,</li>
 *     <li>the price currency of a market valuation (the currency the asset is quoted in) never changes;
 *     every unit price is in it,</li>
 *     <li>the kind of the {@link PriceSource} never changes, and an instrument code can never be edited;
 *     the only transition is {@link #detachInstrument(Instant)}, when the instrument is removed,</li>
 *     <li>a fixed-term investment matures after its purchase date,</li>
 *     <li>only types with {@link InvestmentType#isSellable()} can be sold, and only as a whole.</li>
 * </ul>
 */
public class Investment {

    private final InvestmentId id;
    private final UserId ownerId;
    private final InvestmentType type;
    private InvestmentDescription description;
    private ExternalLink link;
    private LocalDate purchaseDate;
    private Valuation valuation;
    private final Instant createdAt;
    private Instant updatedAt;

    private Investment(InvestmentId id,
                       UserId ownerId,
                       InvestmentType type,
                       InvestmentDescription description,
                       ExternalLink link,
                       LocalDate purchaseDate,
                       Valuation valuation,
                       Instant createdAt,
                       Instant updatedAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.ownerId = Objects.requireNonNull(ownerId, "ownerId");
        this.type = Objects.requireNonNull(type, "type");
        this.description = Objects.requireNonNull(description, "description");
        this.link = link;
        this.purchaseDate = Objects.requireNonNull(purchaseDate, "purchaseDate");
        this.valuation = Objects.requireNonNull(valuation, "valuation");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt");
    }

    /**
     * Creates a new investment. The valuation must match the type, e.g. {@link MarketValuation} for a stock
     * with an instrument or manual price source.
     */
    public static Investment open(UserId ownerId,
                                  InvestmentType type,
                                  InvestmentDescription description,
                                  ExternalLink link,
                                  LocalDate purchaseDate,
                                  Valuation valuation,
                                  Instant now) {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(valuation, "valuation");
        Objects.requireNonNull(purchaseDate, "purchaseDate");
        if (valuation.kind() != type.valuationKind()) {
            throw ValuationMismatchException.forType(type, valuation.kind());
        }
        if (valuation instanceof MarketValuation market && !type.allowsPriceSource(market.priceSource().kind())) {
            throw ValuationMismatchException.priceSourceNotAllowed(type, market.priceSource().kind());
        }
        if (valuation instanceof InterestValuation interest) {
            ensureMaturesAfter(purchaseDate, interest.maturityDate());
        }
        return new Investment(InvestmentId.newId(), ownerId, type, description, link, purchaseDate, valuation,
                now, now);
    }

    /**
     * Rebuilds an existing investment, e.g. from persistence. Does not apply creation rules.
     */
    public static Investment restore(InvestmentId id,
                                     UserId ownerId,
                                     InvestmentType type,
                                     InvestmentDescription description,
                                     ExternalLink link,
                                     LocalDate purchaseDate,
                                     Valuation valuation,
                                     Instant createdAt,
                                     Instant updatedAt) {
        return new Investment(id, ownerId, type, description, link, purchaseDate, valuation, createdAt, updatedAt);
    }

    /**
     * Applies a full edit from the user: details plus new valuation terms of the same kind.
     * Fields the user cannot change are checked, not copied: the type, the currency, the price source kind
     * and the instrument code. The latest quote of a market valuation is kept.
     */
    public void revise(InvestmentDescription newDescription,
                       ExternalLink newLink,
                       LocalDate newPurchaseDate,
                       Valuation requested,
                       Instant now) {
        Objects.requireNonNull(requested, "requested");
        ensureKind(requested.kind());
        ensureCurrency(requested.currency());
        switch (requested) {
            case MarketValuation market -> {
                reviseMarketSource(market.priceSource());
                reviseDetails(newDescription, newLink, newPurchaseDate, now);
                revisePosition(market.purchaseValue(), market.averagePurchasePrice(), now);
            }
            case InterestValuation interest -> {
                ensureMaturesAfter(newPurchaseDate, interest.maturityDate());
                this.valuation = interest;
                reviseDetails(newDescription, newLink, newPurchaseDate, now);
            }
            case NominalValuation nominal -> {
                reviseDetails(newDescription, newLink, newPurchaseDate, now);
                reviseAmount(nominal.amount(), now);
            }
        }
    }

    /**
     * Changes the description, the link and the purchase date.
     */
    public void reviseDetails(InvestmentDescription newDescription,
                              ExternalLink newLink,
                              LocalDate newPurchaseDate,
                              Instant now) {
        Objects.requireNonNull(newPurchaseDate, "newPurchaseDate");
        if (valuation instanceof InterestValuation interest) {
            ensureMaturesAfter(newPurchaseDate, interest.maturityDate());
        }
        this.description = Objects.requireNonNull(newDescription, "newDescription");
        this.link = newLink;
        this.purchaseDate = newPurchaseDate;
        touch(now);
    }

    /**
     * Corrects the purchase value and the average purchase unit price of a market-valued investment.
     */
    public void revisePosition(Money newPurchaseValue, UnitPrice newAveragePurchasePrice, Instant now) {
        MarketValuation market = market();
        ensureCurrency(newPurchaseValue.currency());
        ensurePriceCurrency(market, newAveragePurchasePrice.currency());
        this.valuation = market.withPosition(newPurchaseValue, newAveragePurchasePrice);
        touch(now);
    }

    /**
     * Corrects the address of the price link. Only the address changes, the asset stays the same.
     */
    public void changePriceRefreshUrl(PriceRefreshUrl newUrl, Instant now) {
        MarketValuation market = market();
        ensurePriceSource(market, PriceSourceKind.LINK);
        this.valuation = market.withPriceSource(new LinkPriceSource(Objects.requireNonNull(newUrl, "newUrl")));
        touch(now);
    }

    /**
     * Corrects the terms of a bond or a deposit.
     */
    public void reviseInterestTerms(Money newPrincipal,
                                    InterestRate newRate,
                                    CapitalizationPeriod newCapitalization,
                                    LocalDate newMaturityDate,
                                    Instant now) {
        ensureKind(ValuationKind.INTEREST);
        ensureCurrency(newPrincipal.currency());
        ensureMaturesAfter(purchaseDate, newMaturityDate);
        this.valuation = new InterestValuation(newPrincipal, newRate, newCapitalization, newMaturityDate);
        touch(now);
    }

    /**
     * Changes the amount of cash kept aside; cash is never sold, its amount just changes.
     */
    public void reviseAmount(Money newAmount, Instant now) {
        ensureKind(ValuationKind.NOMINAL);
        ensureCurrency(newAmount.currency());
        this.valuation = new NominalValuation(newAmount);
        touch(now);
    }

    /**
     * Applies a price published by the marketdata module for the attached instrument.
     *
     * @return {@code false} when the quote is older than the one already known and was skipped
     */
    public boolean applyInstrumentPrice(InstrumentCode code, PriceQuote quote, Instant now) {
        MarketValuation market = market();
        ensurePriceSource(market, PriceSourceKind.INSTRUMENT);
        InstrumentCode attached = ((InstrumentPriceSource) market.priceSource()).code();
        if (!attached.equals(code)) {
            throw new InstrumentMismatchException(id, attached, code);
        }
        return applyQuote(market, quote, now);
    }

    /**
     * Applies a price read from the price link.
     *
     * @return {@code false} when the quote is older than the one already known and was skipped
     */
    public boolean applyLinkPrice(PriceQuote quote, Instant now) {
        MarketValuation market = market();
        ensurePriceSource(market, PriceSourceKind.LINK);
        return applyQuote(market, quote, now);
    }

    /**
     * Sets a price typed in by the user.
     */
    public void setManualPrice(PriceQuote quote, Instant now) {
        MarketValuation market = market();
        ensurePriceSource(market, PriceSourceKind.MANUAL);
        ensurePriceCurrency(market, quote.currency());
        this.valuation = market.withQuote(quote);
        touch(now);
    }

    /**
     * Called when the instrument was removed in the marketdata module: the investment keeps its latest quote
     * and from now on its price is set manually.
     */
    public void detachInstrument(Instant now) {
        MarketValuation market = market();
        ensurePriceSource(market, PriceSourceKind.INSTRUMENT);
        this.valuation = market.withPriceSource(ManualPriceSource.instance());
        touch(now);
    }

    /**
     * Sells the whole investment. The caller saves the returned sale and removes this investment.
     *
     * @param saleValue what the user received for the whole position, in the investment currency, zero or more
     */
    public InvestmentSale sell(Money saleValue, LocalDate saleDate, Instant now) {
        if (!type.isSellable()) {
            throw new InvestmentNotSellableException(id, type);
        }
        Objects.requireNonNull(saleValue, "saleValue");
        Objects.requireNonNull(saleDate, "saleDate");
        ensureCurrency(saleValue.currency());
        if (saleValue.isNegative()) {
            throw new SaleValueNegativeException();
        }
        if (saleDate.isBefore(purchaseDate)) {
            throw new SaleBeforePurchaseException(purchaseDate, saleDate);
        }
        return InvestmentSale.record(this, saleValue, saleDate, now);
    }

    /**
     * Value of the investment on the given day.
     *
     * @param adjustment applied to market investments quoted in another currency than the investment currency
     */
    public InvestmentValue valueAt(LocalDate date, ForeignPriceAdjustment adjustment) {
        Money current = switch (valuation) {
            case MarketValuation market -> market.currentValue(adjustment);
            case InterestValuation interest -> InterestCalculator.valueAt(interest, purchaseDate, date);
            case NominalValuation nominal -> nominal.amount();
        };
        return new InvestmentValue(date, valuation.purchaseValue(), current);
    }

    /**
     * A fixed-term investment is active until its maturity date (inclusive), any other until it is removed.
     */
    public boolean isActiveAt(LocalDate date) {
        return !(valuation instanceof InterestValuation interest) || !interest.maturityDate().isBefore(date);
    }

    public boolean isSellable() {
        return type.isSellable();
    }

    public boolean isOwnedBy(UserId userId) {
        return ownerId.equals(userId);
    }

    /**
     * Currency the asset is quoted in; every unit price of a market-valued investment is in it.
     *
     * @throws ValuationMismatchException for an investment that is not market-valued
     */
    public Currency priceCurrency() {
        return market().priceCurrency();
    }

    /**
     * Code of the attached instrument, empty when the price does not come from marketdata.
     */
    public Optional<InstrumentCode> instrumentCode() {
        if (valuation instanceof MarketValuation market && market.priceSource() instanceof InstrumentPriceSource source) {
            return Optional.of(source.code());
        }
        return Optional.empty();
    }

    private void reviseMarketSource(PriceSource requested) {
        MarketValuation market = market();
        PriceSource current = market.priceSource();
        ensurePriceSource(market, requested.kind());
        switch (current) {
            case InstrumentPriceSource attached -> {
                InstrumentCode requestedCode = ((InstrumentPriceSource) requested).code();
                if (!attached.code().equals(requestedCode)) {
                    throw new InstrumentMismatchException(id, attached.code(), requestedCode);
                }
            }
            case LinkPriceSource ignored -> this.valuation = market.withPriceSource(requested);
            case ManualPriceSource ignored -> {
                // nothing to change
            }
        }
    }

    private boolean applyQuote(MarketValuation market, PriceQuote quote, Instant now) {
        Objects.requireNonNull(quote, "quote");
        ensurePriceCurrency(market, quote.currency());
        if (market.latestQuote().map(quote::isOlderThan).orElse(false)) {
            return false;
        }
        this.valuation = market.withQuote(quote);
        touch(now);
        return true;
    }

    private MarketValuation market() {
        ensureKind(ValuationKind.MARKET);
        return (MarketValuation) valuation;
    }

    private void ensureKind(ValuationKind expected) {
        if (valuation.kind() != expected) {
            throw ValuationMismatchException.forOperation(id, valuation.kind(), expected);
        }
    }

    private void ensurePriceSource(MarketValuation market, PriceSourceKind expected) {
        if (market.priceSource().kind() != expected) {
            throw ValuationMismatchException.priceSourceMismatch(id, market.priceSource().kind(), expected);
        }
    }

    private static void ensurePriceCurrency(MarketValuation market, Currency other) {
        if (market.priceCurrency() != other) {
            throw new CurrencyMismatchException(market.priceCurrency(), other);
        }
    }

    private void ensureCurrency(Currency other) {
        if (valuation.currency() != other) {
            throw new CurrencyMismatchException(valuation.currency(), other);
        }
    }

    private static void ensureMaturesAfter(LocalDate purchaseDate, LocalDate maturityDate) {
        if (!maturityDate.isAfter(purchaseDate)) {
            throw new MaturityBeforePurchaseException(purchaseDate, maturityDate);
        }
    }

    private void touch(Instant now) {
        this.updatedAt = Objects.requireNonNull(now, "now");
    }

    public InvestmentId id() {
        return id;
    }

    public UserId ownerId() {
        return ownerId;
    }

    public InvestmentType type() {
        return type;
    }

    public InvestmentDescription description() {
        return description;
    }

    public Optional<ExternalLink> link() {
        return Optional.ofNullable(link);
    }

    public LocalDate purchaseDate() {
        return purchaseDate;
    }

    public Valuation valuation() {
        return valuation;
    }

    public Currency currency() {
        return valuation.currency();
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }

    /**
     * Aggregates are equal when they have the same identity.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        return o instanceof Investment other && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
