package com.monetra.monetra.marketdata.domain.model;

import com.monetra.monetra.marketdata.domain.event.InstrumentPriceUpdated;
import com.monetra.monetra.marketdata.domain.event.InstrumentRemoved;
import com.monetra.monetra.marketdata.domain.exception.QuoteCurrencyMismatchException;
import com.monetra.monetra.shared.domain.model.Currency;
import com.monetra.monetra.shared.domain.model.InstrumentCode;
import com.monetra.monetra.shared.domain.model.UserId;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

/**
 * Instrument aggregate root: a stock or a cryptocurrency added by a user (the old {@code StockCompany}),
 * with its latest price. Investments attached to the instrument follow its price through
 * {@link InstrumentPriceUpdated}; when it is removed they keep their latest price ({@link InstrumentRemoved}).
 * <p>
 * Invariants:
 * <ul>
 *     <li>the code is set on creation and never changes; it is unique per user (checked by the service),</li>
 *     <li>the price is always greater than zero; its currency is the currency of the instrument,</li>
 *     <li>a price from a provider must be in the instrument currency (no currency conversion),</li>
 *     <li>an older quote never replaces a newer one.</li>
 * </ul>
 */
public class Instrument {

    private final InstrumentId id;
    private final UserId ownerId;
    private InstrumentMarket market;
    private final InstrumentCode code;
    private InstrumentName name;
    private InstrumentIcon icon;
    private InstrumentQuote quote;
    private final Instant createdAt;
    private Instant updatedAt;

    private Instrument(InstrumentId id,
                       UserId ownerId,
                       InstrumentMarket market,
                       InstrumentCode code,
                       InstrumentName name,
                       InstrumentIcon icon,
                       InstrumentQuote quote,
                       Instant createdAt,
                       Instant updatedAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.ownerId = Objects.requireNonNull(ownerId, "ownerId");
        this.market = Objects.requireNonNull(market, "market");
        this.code = Objects.requireNonNull(code, "code");
        this.name = Objects.requireNonNull(name, "name");
        this.icon = icon;
        this.quote = Objects.requireNonNull(quote, "quote");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt");
    }

    /**
     * Adds a new instrument with a starting price typed in by the user. The caller checks that the code is
     * not used yet by this user.
     */
    public static Instrument add(UserId ownerId,
                                 InstrumentMarket market,
                                 InstrumentCode code,
                                 InstrumentName name,
                                 InstrumentPrice price,
                                 Instant now) {
        Objects.requireNonNull(price, "price");
        return new Instrument(InstrumentId.newId(), ownerId, market, code, name, null,
                InstrumentQuote.manual(price, now), now, now);
    }

    /**
     * Rebuilds an existing instrument, e.g. from persistence. Does not apply creation rules.
     */
    public static Instrument restore(InstrumentId id,
                                     UserId ownerId,
                                     InstrumentMarket market,
                                     InstrumentCode code,
                                     InstrumentName name,
                                     InstrumentIcon icon,
                                     InstrumentQuote quote,
                                     Instant createdAt,
                                     Instant updatedAt) {
        return new Instrument(id, ownerId, market, code, name, icon, quote, createdAt, updatedAt);
    }

    /**
     * Changes everything except the code and the price.
     */
    public void revise(InstrumentMarket newMarket, InstrumentName newName, Instant now) {
        this.market = Objects.requireNonNull(newMarket, "newMarket");
        this.name = Objects.requireNonNull(newName, "newName");
        touch(now);
    }

    /**
     * Sets a price typed in by the user. This is also how the currency of the instrument is changed.
     *
     * @return {@code false} when the price and currency did not change (no price update is published)
     */
    public boolean changePriceManually(InstrumentPrice newPrice, Instant now) {
        Objects.requireNonNull(newPrice, "newPrice");
        if (newPrice.equals(quote.price())) {
            return false;
        }
        this.quote = InstrumentQuote.manual(newPrice, now);
        touch(now);
        return true;
    }

    /**
     * Applies a price fetched from a market data provider.
     *
     * @return {@code false} when the quote is older than the one already known and was skipped
     * @throws QuoteCurrencyMismatchException when the quote is in another currency than the instrument
     */
    public boolean applyMarketQuote(InstrumentQuote newQuote, Instant now) {
        Objects.requireNonNull(newQuote, "newQuote");
        if (newQuote.currency() != currency()) {
            throw new QuoteCurrencyMismatchException(id, currency(), newQuote.currency());
        }
        if (newQuote.isOlderThan(quote)) {
            return false;
        }
        this.quote = newQuote;
        touch(now);
        return true;
    }

    /**
     * Records that a new icon file was stored for this instrument.
     */
    public void changeIcon(IconContentType contentType, Instant now) {
        this.icon = new InstrumentIcon(contentType, now);
        touch(now);
    }

    /**
     * @return {@code false} when the instrument had no icon
     */
    public boolean removeIcon(Instant now) {
        if (icon == null) {
            return false;
        }
        this.icon = null;
        touch(now);
        return true;
    }

    public InstrumentPriceUpdated priceUpdatedEvent() {
        return new InstrumentPriceUpdated(ownerId, code, quote.price().amount(), quote.currency(), quote.quotedAt());
    }

    public InstrumentRemoved removedEvent() {
        return new InstrumentRemoved(ownerId, code);
    }

    private void touch(Instant now) {
        this.updatedAt = Objects.requireNonNull(now, "now");
    }

    public InstrumentId id() {
        return id;
    }

    public UserId ownerId() {
        return ownerId;
    }

    public InstrumentMarket market() {
        return market;
    }

    public InstrumentType type() {
        return market.type();
    }

    public InstrumentCode code() {
        return code;
    }

    public InstrumentName name() {
        return name;
    }

    public Optional<InstrumentIcon> icon() {
        return Optional.ofNullable(icon);
    }

    public InstrumentQuote quote() {
        return quote;
    }

    public Currency currency() {
        return quote.currency();
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        return o instanceof Instrument other && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "Instrument[" + id + ", " + market + ":" + code + "]";
    }
}
