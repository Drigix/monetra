package com.monetra.monetra.report.domain.model;

import java.util.Objects;

/**
 * Single labelled value outside of a table, e.g. "Yearly balance: 12 000.00 PLN".
 *
 * @param key   stable technical name, used as the property name in JSON
 * @param label name shown to the user, already translated
 * @param value may be {@code null} when there is nothing to show
 */
public record ReportField(String key, String label, ReportValueType type, Object value) {

    public ReportField {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(label, "label");
        Objects.requireNonNull(type, "type");
        type.requireMatching(key, value);
    }
}
