package com.monetra.monetra.report.infrastructure.writer.xlsx;

import com.monetra.monetra.report.domain.model.ReportDocument;
import com.monetra.monetra.report.domain.model.ReportSection;
import com.monetra.monetra.report.infrastructure.writer.SampleReport;
import com.monetra.monetra.shared.domain.model.MonthRange;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

class XlsxReportWriterTest {

    private final XlsxReportWriter writer = new XlsxReportWriter();

    @Test
    void writesSectionsAsSheetsWithTypedCells() throws IOException {
        byte[] file = writer.write(SampleReport.create(Locale.of("pl")));

        try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(file))) {
            DataFormatter display = new DataFormatter(Locale.ENGLISH);
            Sheet incomes = workbook.getSheet("Przychody");
            assertThat(incomes.getRow(1).getCell(0).getStringCellValue()).isEqualTo("2026");
            assertThat(incomes.getRow(3).getCell(1).getNumericCellValue()).isEqualTo(1224.50);
            assertThat(incomes.getRow(5).getCell(0).getStringCellValue()).isEqualTo("Miesiąc");
            assertThat(display.formatCellValue(incomes.getRow(6).getCell(0))).isEqualTo("2026-01");
            assertThat(display.formatCellValue(incomes.getRow(6).getCell(2))).isEqualTo("1,234.50 PLN");
            assertThat(incomes.getRow(8).getCell(0).getStringCellValue()).isEqualTo("Razem");
            assertThat(incomes.getRow(8).getCell(2).getNumericCellValue()).isEqualTo(1224.50);

            Sheet positions = workbook.getSheet("Inwestycje");
            assertThat(positions.getRow(4).getCell(1).getLocalDateTimeCellValue().toLocalDate())
                    .isEqualTo(LocalDate.of(2026, 3, 31));
            assertThat(display.formatCellValue(positions.getRow(4).getCell(2))).isEqualTo("0.00000012");
            assertThat(display.formatCellValue(positions.getRow(4).getCell(4))).isEqualTo("12.50%");
            assertThat(display.formatCellValue(positions.getRow(5).getCell(2))).isEqualTo("2");
            assertThat(display.formatCellValue(positions.getRow(5).getCell(3))).isEmpty();
        }
    }

    @Test
    void makesSheetNamesValidAndUnique() throws IOException {
        String title = "Przychody/wydatki z bardzo długim tytułem";
        ReportDocument document = new ReportDocument("Report", MonthRange.year(2026), Locale.ENGLISH,
                LocalDateTime.of(2027, 1, 1, 12, 0),
                List.of(ReportSection.ofSummary("a", title, List.of()), ReportSection.ofSummary("b", title, List.of())));

        try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(writer.write(document)))) {
            assertThat(workbook.getNumberOfSheets()).isEqualTo(2);
            assertThat(workbook.getSheetName(0)).hasSize(31).doesNotContain("/");
            assertThat(workbook.getSheetName(1)).hasSize(31).endsWith(" (2)");
        }
    }
}
