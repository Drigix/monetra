package com.monetra.monetra.report.infrastructure.writer.csv;

import com.monetra.monetra.report.domain.model.ReportColumn;
import com.monetra.monetra.report.domain.model.ReportDocument;
import com.monetra.monetra.report.domain.model.ReportFormat;
import com.monetra.monetra.report.domain.model.ReportSection;
import com.monetra.monetra.report.domain.model.ReportTable;
import com.monetra.monetra.report.domain.model.ReportValueType;
import com.monetra.monetra.report.infrastructure.writer.ReportFileWriter;
import com.monetra.monetra.shared.domain.model.Money;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Writes the table rows only: no summaries and no totals, so that summing a column gives a correct result.
 * Several tables are separated by an empty line and preceded by the section title.
 * <p>
 * Money takes two columns, the amount and its currency. The separators follow the report language,
 * because Excel expects {@code ;} where the decimal separator is a comma.
 */
@Component
public class CsvReportWriter implements ReportFileWriter {

    /** Lets Excel recognize UTF-8. */
    private static final char BYTE_ORDER_MARK = '\uFEFF';

    @Override
    public ReportFormat format() {
        return ReportFormat.CSV;
    }

    @Override
    public byte[] write(ReportDocument document) {
        char decimalSeparator = DecimalFormatSymbols.getInstance(document.locale()).getDecimalSeparator();
        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setDelimiter(decimalSeparator == ',' ? ';' : ',')
                .get();
        List<ReportSection> sections = document.sections().stream()
                .filter(section -> section.table().isPresent())
                .toList();

        StringBuilder out = new StringBuilder().append(BYTE_ORDER_MARK);
        try (CSVPrinter printer = new CSVPrinter(out, format)) {
            for (int i = 0; i < sections.size(); i++) {
                ReportSection section = sections.get(i);
                if (i > 0) {
                    printer.println();
                }
                if (sections.size() > 1) {
                    printer.printRecord(section.title());
                }
                writeTable(printer, section.table().orElseThrow(), document.locale(), decimalSeparator);
            }
        } catch (IOException ex) {
            throw new UncheckedIOException("CSV report could not be written", ex);
        }
        return out.toString().getBytes(StandardCharsets.UTF_8);
    }

    private static void writeTable(CSVPrinter printer, ReportTable table, Locale locale, char decimalSeparator)
            throws IOException {
        printer.printRecord(headers(table.columns(), locale));
        for (List<Object> row : table.rows()) {
            List<String> cells = new ArrayList<>();
            for (int i = 0; i < row.size(); i++) {
                addCells(cells, table.columns().get(i).type(), row.get(i), decimalSeparator);
            }
            printer.printRecord(cells);
        }
    }

    private static List<String> headers(List<ReportColumn> columns, Locale locale) {
        String currency = "pl".equals(locale.getLanguage()) ? "waluta" : "currency";
        List<String> headers = new ArrayList<>();
        for (ReportColumn column : columns) {
            switch (column.type()) {
                case MONEY -> {
                    headers.add(column.label());
                    headers.add(column.label() + " (" + currency + ")");
                }
                case PERCENT -> headers.add(column.label() + " (%)");
                default -> headers.add(column.label());
            }
        }
        return headers;
    }

    private static void addCells(List<String> cells, ReportValueType type, Object value, char decimalSeparator) {
        switch (type) {
            case MONEY -> {
                Money money = (Money) value;
                cells.add(money == null ? "" : number(money.amount(), decimalSeparator));
                cells.add(money == null ? "" : money.currency().name());
            }
            case DECIMAL, PERCENT -> cells.add(value == null ? "" : number((BigDecimal) value, decimalSeparator));
            case TEXT, INTEGER, DATE, MONTH -> cells.add(value == null ? "" : value.toString());
        }
    }

    private static String number(BigDecimal value, char decimalSeparator) {
        return value.toPlainString().replace('.', decimalSeparator);
    }
}
