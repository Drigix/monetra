package com.monetra.monetra.shared.domain.model;

import com.monetra.monetra.shared.domain.exception.InvalidMonthRangeException;

import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Closed range of calendar months, from {@code from} to {@code to} (both included).
 * Used for records that belong to a whole month, e.g. incomes and expenses.
 */
public record MonthRange(YearMonth from, YearMonth to) {

    public MonthRange {
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(to, "to");
        if (from.isAfter(to)) {
            throw new InvalidMonthRangeException(from, to);
        }
    }

    public static MonthRange of(YearMonth from, YearMonth to) {
        return new MonthRange(from, to);
    }

    public static MonthRange single(YearMonth month) {
        return new MonthRange(month, month);
    }

    public static MonthRange year(int year) {
        return new MonthRange(YearMonth.of(year, 1), YearMonth.of(year, 12));
    }

    /**
     * Number of months in the range, at least 1.
     */
    public int length() {
        return (int) ChronoUnit.MONTHS.between(from, to) + 1;
    }

    public boolean isSingleMonth() {
        return from.equals(to);
    }

    public boolean contains(YearMonth month) {
        return !month.isBefore(from) && !month.isAfter(to);
    }

    /**
     * All months of the range in ascending order.
     */
    public List<YearMonth> months() {
        List<YearMonth> months = new ArrayList<>(length());
        for (YearMonth cursor = from; !cursor.isAfter(to); cursor = cursor.plusMonths(1)) {
            months.add(cursor);
        }
        return months;
    }

    @Override
    public String toString() {
        return from + ".." + to;
    }
}
