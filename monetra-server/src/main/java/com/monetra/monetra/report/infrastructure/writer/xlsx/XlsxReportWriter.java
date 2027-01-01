package com.monetra.monetra.report.infrastructure.writer.xlsx;

import com.monetra.monetra.report.domain.model.ReportColumn;
import com.monetra.monetra.report.domain.model.ReportDocument;
import com.monetra.monetra.report.domain.model.ReportField;
import com.monetra.monetra.report.domain.model.ReportFormat;
import com.monetra.monetra.report.domain.model.ReportSection;
import com.monetra.monetra.report.domain.model.ReportTable;
import com.monetra.monetra.report.domain.model.ReportTotals;
import com.monetra.monetra.report.infrastructure.writer.ReportFileWriter;
import com.monetra.monetra.report.infrastructure.writer.ReportTextFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.WorkbookUtil;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Writes one sheet per section: report title, period, summary fields and the table.
 * Numbers and dates are real Excel values, so they can be sorted, filtered and summed.
 */
@Component
public class XlsxReportWriter implements ReportFileWriter {

    private static final int MAX_SHEET_NAME_LENGTH = 31;
    private static final int MIN_COLUMN_WIDTH = 10;
    private static final int MAX_COLUMN_WIDTH = 60;
    /** POI measures column width in 1/256 of a character. */
    private static final int WIDTH_UNIT = 256;

    @Override
    public ReportFormat format() {
        return ReportFormat.XLSX;
    }

    @Override
    public byte[] write(ReportDocument document) {
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            XlsxCells cells = new XlsxCells(workbook);
            ReportTextFormatter formatter = new ReportTextFormatter(document.locale());
            Set<String> sheetNames = new HashSet<>();
            for (ReportSection section : document.sections()) {
                Sheet sheet = workbook.createSheet(uniqueSheetName(section.title(), sheetNames));
                writeSection(sheet, document, section, cells, formatter);
            }
            workbook.write(out);
            return out.toByteArray();
        } catch (IOException ex) {
            throw new UncheckedIOException("XLSX report could not be written", ex);
        }
    }

    private static void writeSection(Sheet sheet, ReportDocument document, ReportSection section,
                                     XlsxCells cells, ReportTextFormatter formatter) {
        int rowIndex = 0;
        cells.title(sheet.createRow(rowIndex++), document.title());
        cells.text(sheet.createRow(rowIndex++), 0, formatter.format(document.period()));
        rowIndex++;

        for (ReportField field : section.summary()) {
            Row row = sheet.createRow(rowIndex++);
            cells.label(row, 0, field.label());
            cells.value(row, 1, field.type(), field.value(), false);
        }
        if (!section.summary().isEmpty()) {
            rowIndex++;
        }

        if (section.table().isPresent()) {
            writeTable(sheet, rowIndex, section.table().get(), cells);
        }
        setColumnWidths(sheet, section, formatter);
    }

    private static void writeTable(Sheet sheet, int headerIndex, ReportTable table, XlsxCells cells) {
        List<ReportColumn> columns = table.columns();
        Row header = sheet.createRow(headerIndex);
        for (int i = 0; i < columns.size(); i++) {
            cells.header(header, i, columns.get(i));
        }

        int rowIndex = headerIndex + 1;
        for (List<Object> values : table.rows()) {
            Row row = sheet.createRow(rowIndex++);
            for (int i = 0; i < columns.size(); i++) {
                cells.value(row, i, columns.get(i).type(), values.get(i), false);
            }
        }
        // The totals stay outside of the filter, otherwise Excel would sort them together with the data
        sheet.setAutoFilter(new CellRangeAddress(headerIndex, rowIndex - 1, 0, columns.size() - 1));

        if (table.totals().isPresent()) {
            ReportTotals totals = table.totals().get();
            Row row = sheet.createRow(rowIndex);
            cells.totalLabel(row, totals.label());
            for (int i = 1; i < columns.size(); i++) {
                ReportColumn column = columns.get(i);
                cells.value(row, i, column.type(), totals.values().get(column.key()), true);
            }
        }
    }

    /**
     * Widths come from the text length. POI's own auto-sizing needs fonts installed on the server.
     */
    private static void setColumnWidths(Sheet sheet, ReportSection section, ReportTextFormatter formatter) {
        int columnCount = Math.max(section.summary().isEmpty() ? 0 : 2,
                section.table().map(table -> table.columns().size()).orElse(0));
        int[] widths = new int[columnCount];
        for (ReportField field : section.summary()) {
            widths[0] = Math.max(widths[0], field.label().length());
            widths[1] = Math.max(widths[1], formatter.format(field.type(), field.value()).length());
        }
        section.table().ifPresent(table -> {
            for (int i = 0; i < table.columns().size(); i++) {
                ReportColumn column = table.columns().get(i);
                // Room for the filter button next to the header
                widths[i] = Math.max(widths[i], column.label().length() + 3);
                for (List<Object> row : table.rows()) {
                    widths[i] = Math.max(widths[i], formatter.format(column.type(), row.get(i)).length());
                }
                Object total = table.totals().map(totals -> totals.values().get(column.key())).orElse(null);
                widths[i] = Math.max(widths[i], formatter.format(column.type(), total).length());
            }
        });
        for (int i = 0; i < columnCount; i++) {
            int width = Math.clamp(widths[i] + 2, MIN_COLUMN_WIDTH, MAX_COLUMN_WIDTH);
            sheet.setColumnWidth(i, width * WIDTH_UNIT);
        }
    }

    /**
     * Excel limits the length and characters of a sheet name and compares the names ignoring case.
     */
    private static String uniqueSheetName(String title, Set<String> usedNames) {
        String base = WorkbookUtil.createSafeSheetName(title);
        String name = base;
        for (int i = 2; !usedNames.add(name.toLowerCase(Locale.ROOT)); i++) {
            String suffix = " (" + i + ")";
            name = base.substring(0, Math.min(base.length(), MAX_SHEET_NAME_LENGTH - suffix.length())) + suffix;
        }
        return name;
    }
}
