package com.monetra.monetra.report.infrastructure.writer.pdf;

import org.openpdf.text.Document;
import org.openpdf.text.Element;
import org.openpdf.text.Phrase;
import org.openpdf.text.pdf.ColumnText;
import org.openpdf.text.pdf.PdfContentByte;
import org.openpdf.text.pdf.PdfPageEventHelper;
import org.openpdf.text.pdf.PdfTemplate;
import org.openpdf.text.pdf.PdfWriter;

/**
 * Footer of every page: creation time on the left, "page / page count" on the right.
 */
final class PdfPageFooter extends PdfPageEventHelper {

    private static final float DISTANCE_FROM_CONTENT = 20;
    private static final float PAGE_COUNT_WIDTH = 16;

    private final PdfFonts fonts;
    private final String generatedAt;
    /** Filled when the document is closed, because the page count is not known earlier. */
    private PdfTemplate pageCount;

    PdfPageFooter(PdfFonts fonts, String generatedAt) {
        this.fonts = fonts;
        this.generatedAt = generatedAt;
    }

    @Override
    public void onOpenDocument(PdfWriter writer, Document document) {
        pageCount = writer.getDirectContent().createTemplate(PAGE_COUNT_WIDTH, 12);
    }

    @Override
    public void onEndPage(PdfWriter writer, Document document) {
        PdfContentByte canvas = writer.getDirectContent();
        float y = document.bottom() - DISTANCE_FROM_CONTENT;
        float pageCountX = document.right() - PAGE_COUNT_WIDTH;
        ColumnText.showTextAligned(canvas, Element.ALIGN_LEFT, new Phrase(generatedAt, fonts.text()),
                document.left(), y, 0);
        ColumnText.showTextAligned(canvas, Element.ALIGN_RIGHT,
                new Phrase(writer.getPageNumber() + " /", fonts.text()), pageCountX, y, 0);
        // The template is moved down by 2, so that letters reaching below the line are not cut off
        canvas.addTemplate(pageCount, pageCountX, y - 2);
    }

    @Override
    public void onCloseDocument(PdfWriter writer, Document document) {
        // The writer is already on the page after the last one
        ColumnText.showTextAligned(pageCount, Element.ALIGN_LEFT,
                new Phrase(String.valueOf(writer.getPageNumber() - 1), fonts.text()), 2, 2, 0);
    }
}
