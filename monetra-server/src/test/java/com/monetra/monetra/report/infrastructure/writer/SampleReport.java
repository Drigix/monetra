package com.monetra.monetra.report.infrastructure.writer;

import com.monetra.monetra.report.domain.model.ReportDocument;
import com.monetra.monetra.report.domain.model.ReportField;
import com.monetra.monetra.report.domain.model.ReportSection;
import com.monetra.monetra.report.domain.model.ReportTable;
import com.monetra.monetra.report.domain.model.ReportTotals;
import com.monetra.monetra.shared.domain.model.Currency;
import com.monetra.monetra.shared.domain.model.Money;
import com.monetra.monetra.shared.domain.model.MonthRange;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static com.monetra.monetra.report.domain.model.ReportValueType.DATE;
import static com.monetra.monetra.report.domain.model.ReportValueType.DECIMAL;
import static com.monetra.monetra.report.domain.model.ReportValueType.INTEGER;
import static com.monetra.monetra.report.domain.model.ReportValueType.MONEY;
import static com.monetra.monetra.report.domain.model.ReportValueType.MONTH;
import static com.monetra.monetra.report.domain.model.ReportValueType.PERCENT;
import static com.monetra.monetra.report.domain.model.ReportValueType.TEXT;

/**
 * Two sections with different columns, covering every value type and an empty cell.
 */
public final class SampleReport {

    private record MonthRow(YearMonth month, long entries, Money income) {
    }

    private record PositionRow(String name, LocalDate purchased, BigDecimal units, Money value, BigDecimal profit) {
    }

    private SampleReport() {
    }

    public static ReportDocument create(Locale locale) {
        return document(locale, List.of(incomes(), positions()));
    }

    public static ReportDocument withIncomesOnly(Locale locale) {
        return document(locale, List.of(incomes()));
    }

    private static ReportDocument document(Locale locale, List<ReportSection> sections) {
        return new ReportDocument("Roczne zestawienie – zażółć gęślą jaźń", MonthRange.year(2026), locale,
                LocalDateTime.of(2027, 1, 1, 12, 30), sections);
    }

    private static ReportSection incomes() {
        ReportTable table = ReportTable.of(List.of(
                        new MonthRow(YearMonth.of(2026, 1), 3, pln("1234.50")),
                        new MonthRow(YearMonth.of(2026, 2), 1, pln("-10"))))
                .column("month", "Miesiąc", MONTH, MonthRow::month)
                .column("entries", "Liczba wpisów", INTEGER, MonthRow::entries)
                .column("income", "Przychody", MONEY, MonthRow::income)
                .totals(new ReportTotals("Razem", Map.of("income", pln("1224.50"))))
                .build();
        return ReportSection.of("incomes", "Przychody",
                List.of(new ReportField("balance", "Bilans roku", MONEY, pln("1224.50"))), table);
    }

    private static ReportSection positions() {
        ReportTable table = ReportTable.of(List.of(
                        new PositionRow("Spółka \"Żubr\"; S.A.", LocalDate.of(2026, 3, 31), new BigDecimal("0.00000012"),
                                Money.of("2500", Currency.USD), new BigDecimal("12.50")),
                        new PositionRow("Złoto", LocalDate.of(2026, 4, 1), new BigDecimal("2"), null, null)))
                .column("name", "Nazwa", TEXT, PositionRow::name)
                .column("purchased", "Data zakupu", DATE, PositionRow::purchased)
                .column("units", "Ilość", DECIMAL, PositionRow::units)
                .column("value", "Wartość", MONEY, PositionRow::value)
                .column("profit", "Zysk", PERCENT, PositionRow::profit)
                .build();
        return ReportSection.ofTable("positions", "Inwestycje", table);
    }

    private static Money pln(String amount) {
        return Money.of(amount, Currency.PLN);
    }
}
