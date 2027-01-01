package com.monetra.monetra.report.domain.model;

import java.util.Objects;

/**
 * Column of a report table.
 *
 * @param key   stable technical name, used as the property name in JSON
 * @param label header shown to the user, already translated. Without units: the writers add the currency or %
 */
public record ReportColumn(String key, String label, ReportValueType type) {

    public ReportColumn {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(label, "label");
        Objects.requireNonNull(type, "type");
    }
}
