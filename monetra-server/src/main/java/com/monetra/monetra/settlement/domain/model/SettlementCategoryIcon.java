package com.monetra.monetra.settlement.domain.model;

import com.monetra.monetra.shared.domain.exception.DomainValidationException;

import java.util.regex.Pattern;

/**
 * Name of the icon shown by the client, e.g. {@code pi-chart-line}. The domain checks only the format,
 * the list of icons to choose from belongs to the client.
 */
public record SettlementCategoryIcon(String value) {

    public static final int MAX_LENGTH = 50;
    private static final Pattern ALLOWED = Pattern.compile("[a-z0-9]+(-[a-z0-9]+)*");

    public SettlementCategoryIcon {
        if (value == null || value.isBlank()) {
            throw new DomainValidationException("settlement.category.icon.blank", "Category icon must not be blank");
        }
        value = value.trim();
        if (value.length() > MAX_LENGTH || !ALLOWED.matcher(value).matches()) {
            throw new DomainValidationException("settlement.category.icon.invalid",
                    "Category icon must be an icon name like pi-chart-line, at most " + MAX_LENGTH + " characters");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
