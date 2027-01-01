package com.monetra.monetra.report.domain.model;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Part of a report with its own heading: summary fields, a table, or both.
 * A section becomes a sheet in XLSX and a chapter in PDF.
 */
public final class ReportSection {

    private final String key;
    private final String title;
    private final List<ReportField> summary;
    private final ReportTable table;

    private ReportSection(String key, String title, List<ReportField> summary, ReportTable table) {
        this.key = Objects.requireNonNull(key, "key");
        this.title = Objects.requireNonNull(title, "title");
        this.summary = List.copyOf(summary);
        this.table = table;
        Set<String> keys = new HashSet<>();
        for (ReportField field : this.summary) {
            if (!keys.add(field.key())) {
                throw new IllegalArgumentException("Duplicated report field: " + field.key());
            }
        }
    }

    public static ReportSection of(String key, String title, List<ReportField> summary, ReportTable table) {
        return new ReportSection(key, title, summary, Objects.requireNonNull(table, "table"));
    }

    public static ReportSection ofTable(String key, String title, ReportTable table) {
        return of(key, title, List.of(), table);
    }

    public static ReportSection ofSummary(String key, String title, List<ReportField> summary) {
        return new ReportSection(key, title, summary, null);
    }

    public String key() {
        return key;
    }

    public String title() {
        return title;
    }

    public List<ReportField> summary() {
        return summary;
    }

    public Optional<ReportTable> table() {
        return Optional.ofNullable(table);
    }
}
