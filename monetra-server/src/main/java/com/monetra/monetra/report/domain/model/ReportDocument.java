package com.monetra.monetra.report.domain.model;

import com.monetra.monetra.shared.domain.model.MonthRange;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Complete content of a report, independent of the file format. All texts are already translated.
 *
 * @param period      months covered by the report
 * @param locale      language of the report, decides how numbers and dates are written
 * @param generatedAt creation time in the time zone of the user
 */
public record ReportDocument(String title,
                             MonthRange period,
                             Locale locale,
                             LocalDateTime generatedAt,
                             List<ReportSection> sections) {

    public ReportDocument {
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(period, "period");
        Objects.requireNonNull(locale, "locale");
        Objects.requireNonNull(generatedAt, "generatedAt");
        sections = List.copyOf(sections);
        if (sections.isEmpty()) {
            throw new IllegalArgumentException("Report must have at least one section");
        }
    }
}
