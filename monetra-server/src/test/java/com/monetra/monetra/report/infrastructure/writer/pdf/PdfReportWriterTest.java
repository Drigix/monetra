package com.monetra.monetra.report.infrastructure.writer.pdf;

import com.monetra.monetra.report.domain.model.ReportDocument;
import com.monetra.monetra.report.domain.model.ReportSection;
import com.monetra.monetra.report.domain.model.ReportTable;
import com.monetra.monetra.report.domain.model.ReportValueType;
import com.monetra.monetra.report.infrastructure.writer.SampleReport;
import com.monetra.monetra.shared.domain.model.MonthRange;
import org.junit.jupiter.api.Test;
import org.openpdf.text.pdf.PdfReader;
import org.openpdf.text.pdf.parser.PdfTextExtractor;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.stream.LongStream;

import static org.assertj.core.api.Assertions.assertThat;

class PdfReportWriterTest {

    private final PdfReportWriter writer = new PdfReportWriter();

    @Test
    void writesPolishTextAndFormattedValues() throws IOException {
        String text = textOfPage(writer.write(SampleReport.create(Locale.of("pl"))), 1);

        assertThat(text).contains("zażółć gęślą jaźń", "styczeń 2026", "1 234,50 PLN", "31.03.2026", "12,50%", "Razem");
    }

    @Test
    void repeatsTableHeaderAndTurnsWideTablesToLandscape() throws IOException {
        ReportTable.Builder<Long> table = ReportTable.of(LongStream.range(0, 100).boxed().toList());
        for (int i = 0; i < 7; i++) {
            table.column("c" + i, "Column" + i, ReportValueType.INTEGER, value -> value);
        }
        byte[] file = writer.write(new ReportDocument("Report", MonthRange.year(2026), Locale.ENGLISH,
                LocalDateTime.of(2027, 1, 1, 12, 0), List.of(ReportSection.ofTable("s", "Section", table.build()))));

        try (PdfReader reader = new PdfReader(file)) {
            assertThat(reader.getNumberOfPages()).isGreaterThan(1);
            assertThat(reader.getPageSizeWithRotation(1).getWidth())
                    .isGreaterThan(reader.getPageSizeWithRotation(1).getHeight());
        }
        assertThat(textOfPage(file, 2)).contains("Column0");
    }

    private static String textOfPage(byte[] file, int page) throws IOException {
        try (PdfReader reader = new PdfReader(file)) {
            return new PdfTextExtractor(reader).getTextFromPage(page).replaceAll("[\\s\u00A0]+", " ");
        }
    }
}
