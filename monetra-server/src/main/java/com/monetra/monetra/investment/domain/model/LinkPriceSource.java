package com.monetra.monetra.investment.domain.model;

import java.util.Objects;

/**
 * Price is read from a link on the user's request, e.g. the price of a gold or silver coin.
 */
public record LinkPriceSource(PriceRefreshUrl url) implements PriceSource {

    public LinkPriceSource {
        Objects.requireNonNull(url, "url");
    }

    @Override
    public PriceSourceKind kind() {
        return PriceSourceKind.LINK;
    }
}
