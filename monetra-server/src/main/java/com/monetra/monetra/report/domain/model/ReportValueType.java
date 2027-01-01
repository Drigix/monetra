package com.monetra.monetra.report.domain.model;

import com.monetra.monetra.shared.domain.model.Money;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

/**
 * Kind of a value shown in a report. A report only picks the type; every file format decides
 * how to present it (e.g. a real date cell in XLSX, an ISO date in JSON).
 */
public enum ReportValueType {
    TEXT(String.class, false),
    INTEGER(Long.class, true),
    DECIMAL(BigDecimal.class, true),
    MONEY(Money.class, true),
    PERCENT(BigDecimal.class, true),
    DATE(LocalDate.class, false),
    MONTH(YearMonth.class, false);

    private final Class<?> javaType;
    private final boolean numeric;

    ReportValueType(Class<?> javaType, boolean numeric) {
        this.javaType = javaType;
        this.numeric = numeric;
    }

    public boolean isNumeric() {
        return numeric;
    }

    /**
     * @throws IllegalArgumentException when the value is not of the Java type expected for this kind;
     *                                  {@code null} is allowed and means an empty cell
     */
    void requireMatching(String key, Object value) {
        if (value != null && !javaType.isInstance(value)) {
            throw new IllegalArgumentException("Value of '%s' must be %s, but was %s"
                    .formatted(key, javaType.getSimpleName(), value.getClass().getSimpleName()));
        }
    }
}
