package com.monetra.monetra.settlement.domain.model;

import com.monetra.monetra.settlement.domain.exception.SettlementAlreadyInSeriesException;
import com.monetra.monetra.settlement.domain.exception.SettlementAmountNotPositiveException;
import com.monetra.monetra.settlement.domain.exception.SettlementReadOnlyException;
import com.monetra.monetra.shared.domain.model.ExternalLink;
import com.monetra.monetra.shared.domain.model.Money;
import com.monetra.monetra.shared.domain.model.UserId;

import java.time.Instant;
import java.time.YearMonth;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Settlement aggregate root: one income ({@link SettlementType#IN}) or expense ({@link SettlementType#OUT})
 * of a user in one calendar month.
 * <p>
 * An income or expense entered for a month range (from A to B) is stored as one entry per month;
 * the entries share a {@link SettlementSeriesId}. A single-month entry has no series.
 * <p>
 * Invariants:
 * <ul>
 *     <li>the amount is always greater than zero, the direction is given only by {@link #type()},</li>
 *     <li>the type is set on creation and never changes,</li>
 *     <li>the period is a whole month,</li>
 *     <li>entries not created manually (see {@link SettlementSource}) cannot be changed by the user,
 *     except for their category,</li>
 *     <li>the category is optional and only a label, see {@link SettlementCategory}.</li>
 * </ul>
 */
public class Settlement {

    private final SettlementId id;
    private final UserId ownerId;
    private SettlementSeriesId seriesId;
    private SettlementCategoryId categoryId;
    private final SettlementType type;
    private YearMonth period;
    private SettlementDescription description;
    private ExternalLink link;
    private Money amount;
    private final SettlementSource source;
    private final Instant createdAt;
    private Instant updatedAt;

    private Settlement(SettlementId id,
                       UserId ownerId,
                       SettlementSeriesId seriesId,
                       SettlementCategoryId categoryId,
                       SettlementType type,
                       YearMonth period,
                       SettlementDescription description,
                       ExternalLink link,
                       Money amount,
                       SettlementSource source,
                       Instant createdAt,
                       Instant updatedAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.ownerId = Objects.requireNonNull(ownerId, "ownerId");
        this.seriesId = seriesId;
        this.categoryId = categoryId;
        this.type = Objects.requireNonNull(type, "type");
        this.period = Objects.requireNonNull(period, "period");
        this.description = Objects.requireNonNull(description, "description");
        this.link = link;
        this.amount = requirePositive(amount);
        this.source = Objects.requireNonNull(source, "source");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt");
    }

    /**
     * Creates a new entry entered by the user. {@code seriesId} is {@code null} for a single-month entry,
     * {@code categoryId} is {@code null} when no category was chosen.
     */
    public static Settlement record(UserId ownerId,
                                    SettlementSeriesId seriesId,
                                    SettlementCategoryId categoryId,
                                    SettlementType type,
                                    YearMonth period,
                                    SettlementDescription description,
                                    ExternalLink link,
                                    Money amount,
                                    Instant now) {
        return new Settlement(SettlementId.newId(), ownerId, seriesId, categoryId, type, period, description, link, amount,
                SettlementSource.manual(), now, now);
    }

    /**
     * Creates an entry from a sold investment: a profit becomes an income, a loss becomes an expense,
     * with the absolute difference as the amount and the {@link SystemSettlementCategory#MARKET}
     * category. Returns empty when there is neither profit nor loss.
     */
    public static Optional<Settlement> fromInvestmentSale(UserId ownerId,
                                                          UUID saleId,
                                                          YearMonth soldIn,
                                                          SettlementDescription description,
                                                          ExternalLink link,
                                                          Money purchaseValue,
                                                          Money saleValue,
                                                          Instant now) {
        Money result = saleValue.minus(purchaseValue);
        if (result.isZero()) {
            return Optional.empty();
        }
        SettlementType type = result.isPositive() ? SettlementType.IN : SettlementType.OUT;
        return Optional.of(new Settlement(SettlementId.newId(), ownerId, null, SystemSettlementCategory.MARKET.id(),
                type, soldIn, description, link, result.abs(), SettlementSource.investmentSale(saleId), now, now));
    }

    /**
     * Rebuilds an existing entry, e.g. from persistence. Does not apply creation rules.
     */
    public static Settlement restore(SettlementId id,
                                     UserId ownerId,
                                     SettlementSeriesId seriesId,
                                     SettlementCategoryId categoryId,
                                     SettlementType type,
                                     YearMonth period,
                                     SettlementDescription description,
                                     ExternalLink link,
                                     Money amount,
                                     SettlementSource source,
                                     Instant createdAt,
                                     Instant updatedAt) {
        return new Settlement(id, ownerId, seriesId, categoryId, type, period, description, link, amount, source,
                createdAt, updatedAt);
    }

    /**
     * Changes the content of this one entry only. The type (income / expense) cannot be changed.
     */
    public void revise(SettlementDescription newDescription,
                       ExternalLink newLink,
                       Money newAmount,
                       Instant now) {
        ensureEditable();
        this.description = Objects.requireNonNull(newDescription, "newDescription");
        this.link = newLink;
        this.amount = requirePositive(newAmount);
        touch(now);
    }

    /**
     * Applies a change made to the whole series: description, link and amount are copied to every entry.
     */
    public void applySeriesChange(SettlementDescription newDescription,
                                  ExternalLink newLink,
                                  Money newAmount,
                                  Instant now) {
        revise(newDescription, newLink, newAmount, now);
    }

    /**
     * Moves this entry to another month. An entry moved out of its place in a series
     * leaves the series, so a series never has two entries in one month.
     */
    public void moveTo(YearMonth newPeriod, Instant now) {
        ensureEditable();
        Objects.requireNonNull(newPeriod, "newPeriod");
        if (newPeriod.equals(period)) {
            return;
        }
        this.period = newPeriod;
        this.seriesId = null;
        touch(now);
    }

    /**
     * Attaches a single-month entry to a series, e.g. when the user extends it to a month range.
     */
    public void joinSeries(SettlementSeriesId newSeriesId, Instant now) {
        ensureEditable();
        Objects.requireNonNull(newSeriesId, "newSeriesId");
        if (newSeriesId.equals(seriesId)) {
            return;
        }
        if (seriesId != null) {
            throw new SettlementAlreadyInSeriesException(id, seriesId);
        }
        this.seriesId = newSeriesId;
        touch(now);
    }

    /**
     * Assigns, replaces or clears ({@code null}) the category. Allowed also for entries created from
     * an investment sale: the category is only a label and does not change the recorded result.
     */
    public void changeCategory(SettlementCategoryId newCategoryId, Instant now) {
        if (Objects.equals(newCategoryId, categoryId)) {
            return;
        }
        this.categoryId = newCategoryId;
        touch(now);
    }

    /**
     * Throws when the user is not allowed to change this entry.
     */
    public void ensureEditable() {
        if (!isEditable()) {
            throw new SettlementReadOnlyException(id, source.origin());
        }
    }

    public boolean isEditable() {
        return source.isManual();
    }

    public boolean isOwnedBy(UserId userId) {
        return ownerId.equals(userId);
    }

    public boolean isInSeries() {
        return seriesId != null;
    }

    /**
     * Amount with a sign: positive for an income, negative for an expense.
     */
    public Money signedAmount() {
        return type == SettlementType.IN ? amount : amount.negate();
    }

    private void touch(Instant now) {
        this.updatedAt = Objects.requireNonNull(now, "now");
    }

    private static Money requirePositive(Money amount) {
        Objects.requireNonNull(amount, "amount");
        if (!amount.isPositive()) {
            throw new SettlementAmountNotPositiveException();
        }
        return amount;
    }

    public SettlementId id() {
        return id;
    }

    public UserId ownerId() {
        return ownerId;
    }

    public Optional<SettlementSeriesId> seriesId() {
        return Optional.ofNullable(seriesId);
    }

    public Optional<SettlementCategoryId> categoryId() {
        return Optional.ofNullable(categoryId);
    }

    public SettlementType type() {
        return type;
    }

    public YearMonth period() {
        return period;
    }

    public SettlementDescription description() {
        return description;
    }

    public Optional<ExternalLink> link() {
        return Optional.ofNullable(link);
    }

    public Money amount() {
        return amount;
    }

    public SettlementSource source() {
        return source;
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
        return o instanceof Settlement other && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
