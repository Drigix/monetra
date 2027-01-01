package com.monetra.monetra.report.infrastructure.writer.pdf;

import com.monetra.monetra.report.domain.model.ReportColumn;
import com.monetra.monetra.report.domain.model.ReportDocument;
import com.monetra.monetra.report.domain.model.ReportField;
import com.monetra.monetra.report.domain.model.ReportFormat;
import com.monetra.monetra.report.domain.model.ReportSection;
import com.monetra.monetra.report.domain.model.ReportTable;
import com.monetra.monetra.report.domain.model.ReportTotals;
import com.monetra.monetra.report.infrastructure.writer.ReportFileWriter;
import com.monetra.monetra.report.infrastructure.writer.ReportTextFormatter;
import org.openpdf.text.Document;
import org.openpdf.text.Element;
import org.openpdf.text.Font;
import org.openpdf.text.PageSize;
import org.openpdf.text.Paragraph;
import org.openpdf.text.Phrase;
import org.openpdf.text.Rectangle;
import org.openpdf.text.pdf.PdfPCell;
import org.openpdf.text.pdf.PdfPTable;
import org.openpdf.text.pdf.PdfWriter;
import org.springframework.stereotype.Component;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.util.List;

/**
 * Writes a printable A4 document: title, period and the sections one below another.
 * Wide tables turn the pages to landscape, and table headers repeat on every page.
 */
@Component
public class PdfReportWriter implements ReportFileWriter {

    private static final int MAX_PORTRAIT_COLUMNS = 6;
    private static final float MARGIN = 36;
    private static final float BOTTOM_MARGIN = 48;
    /** A section starts on a new page when less space than this is left. */
    private static final float MIN_SECTION_SPACE = 110;
    private static final int MIN_COLUMN_WEIGHT = 8;
    private static final int MAX_TEXT_COLUMN_WEIGHT = 40;

    private static final Color HEADER_BACKGROUND = new Color(0xE3, 0xE7, 0xEC);
    private static final Color STRIPE_BACKGROUND = new Color(0xF6, 0xF7, 0xF9);
    private static final Color LINE = new Color(0xC4, 0xCA, 0xD2);

    private final PdfFonts fonts = PdfFonts.load();

    @Override
    public ReportFormat format() {
        return ReportFormat.PDF;
    }

    @Override
    public byte[] write(ReportDocument report) {
        ReportTextFormatter formatter = new ReportTextFormatter(report.locale());
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (Document pdf = new Document(pageSize(report), MARGIN, MARGIN, MARGIN, BOTTOM_MARGIN)) {
            PdfWriter writer = PdfWriter.getInstance(pdf, out);
            writer.setPageEvent(new PdfPageFooter(fonts, formatter.format(report.generatedAt())));
            pdf.addTitle(report.title());
            pdf.open();
            pdf.add(new Paragraph(report.title(), fonts.title()));
            pdf.add(new Paragraph(formatter.format(report.period()), fonts.subtitle()));
            for (ReportSection section : report.sections()) {
                if (writer.getVerticalPosition(true) - pdf.bottom() < MIN_SECTION_SPACE) {
                    pdf.newPage();
                }
                writeSection(pdf, section, formatter);
            }
        }
        return out.toByteArray();
    }

    private static Rectangle pageSize(ReportDocument report) {
        boolean wide = report.sections().stream()
                .flatMap(section -> section.table().stream())
                .anyMatch(table -> table.columns().size() > MAX_PORTRAIT_COLUMNS);
        return wide ? PageSize.A4.rotate() : PageSize.A4;
    }

    private void writeSection(Document pdf, ReportSection section, ReportTextFormatter formatter) {
        Paragraph heading = new Paragraph(section.title(), fonts.heading());
        heading.setSpacingBefore(16);
        heading.setSpacingAfter(8);
        pdf.add(heading);
        if (!section.summary().isEmpty()) {
            pdf.add(summary(section.summary(), formatter));
        }
        if (section.table().isPresent()) {
            pdf.add(table(section.table().get(), formatter));
        }
    }

    private PdfPTable summary(List<ReportField> fields, ReportTextFormatter formatter) {
        PdfPTable summary = new PdfPTable(2);
        summary.setWidthPercentage(60);
        summary.setHorizontalAlignment(Element.ALIGN_LEFT);
        summary.setSpacingAfter(10);
        for (ReportField field : fields) {
            summary.addCell(cell(field.label(), fonts.text(), false, null));
            summary.addCell(cell(formatter.format(field.type(), field.value()), fonts.bold(), true, null));
        }
        return summary;
    }

    private PdfPTable table(ReportTable table, ReportTextFormatter formatter) {
        List<ReportColumn> columns = table.columns();
        PdfPTable pdfTable = new PdfPTable(columnWeights(table, formatter));
        pdfTable.setWidthPercentage(100);
        pdfTable.setHeaderRows(1);

        for (ReportColumn column : columns) {
            pdfTable.addCell(cell(column.label(), fonts.bold(), column.type().isNumeric(), HEADER_BACKGROUND));
        }
        for (int rowIndex = 0; rowIndex < table.rows().size(); rowIndex++) {
            List<Object> row = table.rows().get(rowIndex);
            Color background = rowIndex % 2 == 1 ? STRIPE_BACKGROUND : null;
            for (int i = 0; i < columns.size(); i++) {
                ReportColumn column = columns.get(i);
                String text = formatter.format(column.type(), row.get(i));
                pdfTable.addCell(cell(text, fonts.text(), column.type().isNumeric(), background));
            }
        }
        table.totals().ifPresent(totals -> addTotals(pdfTable, columns, totals, formatter));
        return pdfTable;
    }

    private void addTotals(PdfPTable pdfTable, List<ReportColumn> columns, ReportTotals totals,
                           ReportTextFormatter formatter) {
        pdfTable.addCell(cell(totals.label(), fonts.bold(), false, HEADER_BACKGROUND));
        for (ReportColumn column : columns.subList(1, columns.size())) {
            String text = formatter.format(column.type(), totals.values().get(column.key()));
            pdfTable.addCell(cell(text, fonts.bold(), column.type().isNumeric(), HEADER_BACKGROUND));
        }
    }

    /**
     * Column widths follow the longest text. Only text columns are limited, because they can wrap;
     * a wrapped number would be hard to read.
     */
    private static float[] columnWeights(ReportTable table, ReportTextFormatter formatter) {
        float[] weights = new float[table.columns().size()];
        for (int i = 0; i < weights.length; i++) {
            ReportColumn column = table.columns().get(i);
            int length = Math.max(MIN_COLUMN_WEIGHT, column.label().length());
            for (List<Object> row : table.rows()) {
                length = Math.max(length, formatter.format(column.type(), row.get(i)).length());
            }
            Object total = table.totals().map(totals -> totals.values().get(column.key())).orElse(null);
            length = Math.max(length, formatter.format(column.type(), total).length());
            weights[i] = column.type().isNumeric() ? length : Math.min(length, MAX_TEXT_COLUMN_WEIGHT);
        }
        return weights;
    }

    private static PdfPCell cell(String text, Font font, boolean alignRight, Color background) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setHorizontalAlignment(alignRight ? Element.ALIGN_RIGHT : Element.ALIGN_LEFT);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setPadding(4);
        cell.setBorder(Rectangle.BOTTOM);
        cell.setBorderColor(LINE);
        cell.setBackgroundColor(background);
        return cell;
    }
}
