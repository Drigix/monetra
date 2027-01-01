package com.monetra.monetra.report.infrastructure.writer.xlsx;

import com.monetra.monetra.report.domain.model.ReportColumn;
import com.monetra.monetra.report.domain.model.ReportValueType;
import com.monetra.monetra.shared.domain.model.Money;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Workbook;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.Map;

/**
 * Creates styled cells of one workbook. Styles are reused, because Excel limits their number in a file.
 */
final class XlsxCells {

    private static final String GENERAL = "General";

    private final Workbook workbook;
    private final Font bold;
    private final CellStyle title;
    private final CellStyle label;
    private final CellStyle header;
    private final CellStyle numericHeader;
    private final Map<ValueStyle, CellStyle> valueStyles = new HashMap<>();

    XlsxCells(Workbook workbook) {
        this.workbook = workbook;
        this.bold = workbook.createFont();
        this.bold.setBold(true);

        Font titleFont = workbook.createFont();
        titleFont.setBold(true);
        titleFont.setFontHeightInPoints((short) 14);
        this.title = workbook.createCellStyle();
        this.title.setFont(titleFont);

        this.label = workbook.createCellStyle();
        this.label.setFont(bold);
        this.header = headerStyle(HorizontalAlignment.LEFT);
        this.numericHeader = headerStyle(HorizontalAlignment.RIGHT);
    }

    void title(Row row, String text) {
        styledText(row, 0, text, title);
    }

    void label(Row row, int column, String text) {
        styledText(row, column, text, label);
    }

    void text(Row row, int column, String text) {
        row.createCell(column).setCellValue(text);
    }

    void header(Row row, int index, ReportColumn column) {
        styledText(row, index, column.label(), column.type().isNumeric() ? numericHeader : header);
    }

    void totalLabel(Row row, String text) {
        styledText(row, 0, text, valueStyle(GENERAL, false, true));
    }

    void value(Row row, int column, ReportValueType type, Object value, boolean total) {
        Cell cell = row.createCell(column);
        if (value == null) {
            cell.setCellStyle(valueStyle(GENERAL, false, total));
            return;
        }
        String dataFormat = switch (type) {
            case TEXT -> {
                cell.setCellValue((String) value);
                yield GENERAL;
            }
            case INTEGER -> {
                cell.setCellValue((Long) value);
                yield "#,##0";
            }
            case DECIMAL -> {
                BigDecimal number = (BigDecimal) value;
                cell.setCellValue(number.doubleValue());
                yield decimalFormat(number);
            }
            case MONEY -> {
                Money money = (Money) value;
                cell.setCellValue(money.amount().doubleValue());
                yield "#,##0.00 \"" + money.currency() + "\"";
            }
            case PERCENT -> {
                // Excel keeps percents as fractions: 12.50% is 0.125
                cell.setCellValue(((BigDecimal) value).movePointLeft(2).doubleValue());
                yield "0.00%";
            }
            case DATE -> {
                cell.setCellValue((LocalDate) value);
                yield "yyyy-mm-dd";
            }
            case MONTH -> {
                cell.setCellValue(((YearMonth) value).atDay(1));
                yield "yyyy-mm";
            }
        };
        cell.setCellStyle(valueStyle(dataFormat, type.isNumeric(), total));
    }

    /**
     * Shows exactly the decimal places the number has: {@code #.####} would leave a separator after an integer.
     */
    private static String decimalFormat(BigDecimal number) {
        int scale = number.stripTrailingZeros().scale();
        return scale <= 0 ? "#,##0" : "#,##0." + "0".repeat(scale);
    }

    private CellStyle valueStyle(String dataFormat, boolean numeric, boolean total) {
        return valueStyles.computeIfAbsent(new ValueStyle(dataFormat, numeric, total), key -> {
            CellStyle style = workbook.createCellStyle();
            style.setDataFormat(workbook.createDataFormat().getFormat(dataFormat));
            // Without this Excel aligns dates to the right, away from their header
            style.setAlignment(numeric ? HorizontalAlignment.RIGHT : HorizontalAlignment.LEFT);
            if (total) {
                style.setFont(bold);
                style.setBorderTop(BorderStyle.THIN);
            }
            return style;
        });
    }

    private CellStyle headerStyle(HorizontalAlignment alignment) {
        CellStyle style = workbook.createCellStyle();
        style.setFont(bold);
        style.setAlignment(alignment);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        return style;
    }

    private static void styledText(Row row, int column, String text, CellStyle style) {
        Cell cell = row.createCell(column);
        cell.setCellValue(text);
        cell.setCellStyle(style);
    }

    private record ValueStyle(String dataFormat, boolean numeric, boolean total) {
    }
}
