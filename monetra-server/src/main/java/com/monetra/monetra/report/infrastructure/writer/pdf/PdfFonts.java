package com.monetra.monetra.report.infrastructure.writer.pdf;

import org.librepdf.openpdf.fonts.Liberation;
import org.openpdf.text.Font;
import org.openpdf.text.pdf.BaseFont;

import java.io.IOException;
import java.io.UncheckedIOException;

/**
 * Fonts embedded in the PDF. The built-in PDF fonts do not contain Polish letters.
 */
record PdfFonts(BaseFont regular, BaseFont boldFace) {

    static PdfFonts load() {
        try {
            return new PdfFonts(Liberation.SANS.create().getBaseFont(), Liberation.SANS_BOLD.create().getBaseFont());
        } catch (IOException ex) {
            throw new UncheckedIOException("PDF report fonts could not be loaded", ex);
        }
    }

    Font title() {
        return new Font(boldFace, 18);
    }

    Font subtitle() {
        return new Font(regular, 11);
    }

    Font heading() {
        return new Font(boldFace, 12);
    }

    Font text() {
        return new Font(regular, 8);
    }

    Font bold() {
        return new Font(boldFace, 8);
    }
}
