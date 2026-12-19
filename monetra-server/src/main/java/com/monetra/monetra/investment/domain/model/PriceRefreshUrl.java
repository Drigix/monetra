package com.monetra.monetra.investment.domain.model;

import com.monetra.monetra.shared.domain.exception.DomainValidationException;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;

/**
 * Address that returns the current unit price of an asset, e.g. a gold or silver coin in an online shop.
 * Must be an absolute http(s) address, at most 300 characters.
 */
public record PriceRefreshUrl(String value) {

    public static final int MAX_LENGTH = 300;

    public PriceRefreshUrl {
        if (value == null || value.isBlank()) {
            throw new DomainValidationException("investment.refresh-url.blank", "Refresh url must not be blank");
        }
        value = value.trim();
        if (value.length() > MAX_LENGTH) {
            throw new DomainValidationException("investment.refresh-url.length",
                    "Refresh url must have at most " + MAX_LENGTH + " characters");
        }
        if (!isHttpUrl(value)) {
            throw new DomainValidationException("investment.refresh-url.invalid",
                    "Refresh url must be an absolute http or https address");
        }
    }

    public URI asUri() {
        return URI.create(value);
    }

    private static boolean isHttpUrl(String value) {
        try {
            URI uri = new URI(value);
            String scheme = uri.getScheme();
            return scheme != null
                    && (scheme.toLowerCase(Locale.ROOT).equals("http") || scheme.toLowerCase(Locale.ROOT).equals("https"))
                    && uri.getHost() != null;
        } catch (URISyntaxException ex) {
            return false;
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
