package com.monetra.monetra.report.domain.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

/**
 * Table with columns chosen by the concrete report. Every row has one cell per column, in column order.
 * An empty cell is {@code null}.
 */
public final class ReportTable {

    private final List<ReportColumn> columns;
    private final List<List<Object>> rows;
    private final ReportTotals totals;

    private ReportTable(List<ReportColumn> columns, List<List<Object>> rows, ReportTotals totals) {
        this.columns = columns;
        this.rows = rows;
        this.totals = totals;
    }

    /**
     * Starts a table in which every item of {@code items} becomes one row.
     */
    public static <R> Builder<R> of(List<R> items) {
        return new Builder<>(items);
    }

    public List<ReportColumn> columns() {
        return columns;
    }

    public List<List<Object>> rows() {
        return rows;
    }

    public Optional<ReportTotals> totals() {
        return Optional.ofNullable(totals);
    }

    /**
     * @param <R> type of the source row, e.g. a read model of the concrete report
     */
    public static final class Builder<R> {

        private final List<R> items;
        private final List<ReportColumn> columns = new ArrayList<>();
        private final List<Function<? super R, ?>> values = new ArrayList<>();
        private ReportTotals totals;

        private Builder(List<R> items) {
            this.items = List.copyOf(items);
        }

        /**
         * @param value reads the cell from the source row; its result must match {@code type}
         */
        public Builder<R> column(String key, String label, ReportValueType type, Function<? super R, ?> value) {
            columns.add(new ReportColumn(key, label, type));
            values.add(Objects.requireNonNull(value, "value"));
            return this;
        }

        public Builder<R> totals(ReportTotals totals) {
            this.totals = totals;
            return this;
        }

        public ReportTable build() {
            requireUniqueColumns();
            requireMatchingTotals();
            return new ReportTable(List.copyOf(columns), items.stream().map(this::toRow).toList(), totals);
        }

        private List<Object> toRow(R item) {
            List<Object> cells = new ArrayList<>(columns.size());
            for (int i = 0; i < columns.size(); i++) {
                ReportColumn column = columns.get(i);
                Object cell = values.get(i).apply(item);
                column.type().requireMatching(column.key(), cell);
                cells.add(cell);
            }
            return Collections.unmodifiableList(cells);
        }

        private void requireUniqueColumns() {
            if (columns.isEmpty()) {
                throw new IllegalArgumentException("Report table must have at least one column");
            }
            Set<String> keys = new HashSet<>();
            for (ReportColumn column : columns) {
                if (!keys.add(column.key())) {
                    throw new IllegalArgumentException("Duplicated report column: " + column.key());
                }
            }
        }

        private void requireMatchingTotals() {
            if (totals == null) {
                return;
            }
            totals.values().forEach((key, value) -> columns.stream()
                    .filter(column -> column.key().equals(key))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Total of an unknown report column: " + key))
                    .type().requireMatching(key, value));
            if (totals.values().containsKey(columns.getFirst().key())) {
                throw new IllegalArgumentException("The first report column is reserved for the totals label");
            }
        }
    }
}
