package com.monetra.monetra.investment.domain.model;

import com.monetra.monetra.investment.domain.event.InvestmentSold;
import com.monetra.monetra.shared.domain.model.ExternalLink;
import com.monetra.monetra.shared.domain.model.Money;
import com.monetra.monetra.shared.domain.model.UserId;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

/**
 * A sold investment (the old {@code SoldInvestment}): a read-only record with the realized result.
 * Created only by {@link Investment#sell(Money, LocalDate, Instant)}; values come from the stored investment,
 * never from the request.
 */
public class InvestmentSale {

    private final InvestmentSaleId id;
    private final UserId ownerId;
    private final InvestmentId investmentId;
    private final InvestmentType type;
    private final InvestmentDescription description;
    private final ExternalLink link;
    private final LocalDate purchaseDate;
    private final LocalDate saleDate;
    private final Money purchaseValue;
    private final Money saleValue;
    private final Instant createdAt;

    private InvestmentSale(InvestmentSaleId id,
                           UserId ownerId,
                           InvestmentId investmentId,
                           InvestmentType type,
                           InvestmentDescription description,
                           ExternalLink link,
                           LocalDate purchaseDate,
                           LocalDate saleDate,
                           Money purchaseValue,
                           Money saleValue,
                           Instant createdAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.ownerId = Objects.requireNonNull(ownerId, "ownerId");
        this.investmentId = Objects.requireNonNull(investmentId, "investmentId");
        this.type = Objects.requireNonNull(type, "type");
        this.description = Objects.requireNonNull(description, "description");
        this.link = link;
        this.purchaseDate = Objects.requireNonNull(purchaseDate, "purchaseDate");
        this.saleDate = Objects.requireNonNull(saleDate, "saleDate");
        this.purchaseValue = Objects.requireNonNull(purchaseValue, "purchaseValue");
        this.saleValue = Objects.requireNonNull(saleValue, "saleValue");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
    }

    static InvestmentSale record(Investment investment, Money saleValue, LocalDate saleDate, Instant now) {
        return new InvestmentSale(InvestmentSaleId.newId(),
                investment.ownerId(),
                investment.id(),
                investment.type(),
                investment.description(),
                investment.link().orElse(null),
                investment.purchaseDate(),
                saleDate,
                investment.valuation().purchaseValue(),
                saleValue,
                now);
    }

    /**
     * Rebuilds an existing sale, e.g. from persistence.
     */
    public static InvestmentSale restore(InvestmentSaleId id,
                                         UserId ownerId,
                                         InvestmentId investmentId,
                                         InvestmentType type,
                                         InvestmentDescription description,
                                         ExternalLink link,
                                         LocalDate purchaseDate,
                                         LocalDate saleDate,
                                         Money purchaseValue,
                                         Money saleValue,
                                         Instant createdAt) {
        return new InvestmentSale(id, ownerId, investmentId, type, description, link, purchaseDate, saleDate,
                purchaseValue, saleValue, createdAt);
    }

    /**
     * Realized profit (positive) or loss (negative).
     */
    public Money profit() {
        return saleValue.minus(purchaseValue);
    }

    /**
     * Event to publish after the sale is saved; the settlement module turns it into an income or expense.
     */
    public InvestmentSold toEvent() {
        return new InvestmentSold(id.value(), ownerId, investmentId.value(), type.name(), description.value(),
                link == null ? null : link.value(), saleDate, purchaseValue, saleValue);
    }

    public InvestmentSaleId id() {
        return id;
    }

    public UserId ownerId() {
        return ownerId;
    }

    public InvestmentId investmentId() {
        return investmentId;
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

    public LocalDate saleDate() {
        return saleDate;
    }

    public Money purchaseValue() {
        return purchaseValue;
    }

    public Money saleValue() {
        return saleValue;
    }

    public Instant createdAt() {
        return createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        return o instanceof InvestmentSale other && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
