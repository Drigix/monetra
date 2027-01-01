package com.monetra.monetra.report.infrastructure.writer;

import com.monetra.monetra.report.domain.model.ReportValueType;
import com.monetra.monetra.shared.domain.model.Money;
import com.monetra.monetra.shared.domain.model.MonthRange;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;
import java.util.Locale;

/**
 * Formats report values as text for people to read, in the language of the report.
 * Not thread-safe, create one for every file.
 */
public final class ReportTextFormatter {

    private final DecimalFormat integer;
    private final DecimalFormat decimal;
    private final DecimalFormat fixed;
    private final DateTimeFormatter date;
    private final DateTimeFormatter dateTime;
    private final DateTimeFormatter month;

    public ReportTextFormatter(Locale locale) {
        DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(locale);
        this.integer = new DecimalFormat("#,##0", symbols);
        this.decimal = new DecimalFormat("#,##0.########", symbols);
        this.fixed = new DecimalFormat("#,##0.00", symbols);
        String datePattern = "pl".equals(locale.getLanguage()) ? "dd.MM.yyyy" : "yyyy-MM-dd";
        this.date = DateTimeFormatter.ofPattern(datePattern, locale);
        this.dateTime = DateTimeFormatter.ofPattern(datePattern + " HH:mm", locale);
        this.month = DateTimeFormatter.ofPattern("LLLL yyyy", locale);
    }

    /**
     * @return the text, empty for {@code null}
     */
    public String format(ReportValueType type, Object value) {
        if (value == null) {
            return "";
        }
        return switch (type) {
            case TEXT -> (String) value;
            case INTEGER -> integer.format(value);
            case DECIMAL -> decimal.format(value);
            case MONEY -> money((Money) value);
            case PERCENT -> fixed.format((BigDecimal) value) + "%";
            case DATE -> date.format((TemporalAccessor) value);
            case MONTH -> month.format((TemporalAccessor) value);
        };
    }

    public String format(LocalDateTime value) {
        return dateTime.format(value);
    }

    /**
     * A full calendar year is shortened to its number, e.g. {@code 2026}.
     */
    public String format(MonthRange period) {
        boolean fullYear = period.length() == 12 && period.from().getMonth() == Month.JANUARY;
        if (fullYear) {
            return String.valueOf(period.from().getYear());
        }
        return period.isSingleMonth()
                ? month.format(period.from())
                : month.format(period.from()) + " – " + month.format(period.to());
    }

    private String money(Money money) {
        return fixed.format(money.amount()) + '\u00A0' + money.currency();
    }
}
