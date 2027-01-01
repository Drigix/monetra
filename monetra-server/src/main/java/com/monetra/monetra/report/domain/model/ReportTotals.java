package com.monetra.monetra.report.domain.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Last row of a table. The values are calculated by the module that owns the data, never by the report.
 *
 * @param label  shown in the first column, e.g. "Total"
 * @param values totals by column key; columns that are not listed stay empty
 */
public record ReportTotals(String label, Map<String, Object> values) {

    public ReportTotals {
        Objects.requireNonNull(label, "label");
        values = Collections.unmodifiableMap(new LinkedHashMap<>(values));
    }
}
