package com.monetra.monetra.report.infrastructure.writer.csv;

import com.monetra.monetra.report.infrastructure.writer.SampleReport;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

class CsvReportWriterTest {

    private final CsvReportWriter writer = new CsvReportWriter();

    @Test
    void writesPolishSeparatorsAndSectionsOneBelowAnother() {
        String csv = new String(writer.write(SampleReport.create(Locale.of("pl"))), StandardCharsets.UTF_8);

        assertThat(csv).isEqualTo(String.join("\r\n",
                "\uFEFFPrzychody",
                "Miesiąc;Liczba wpisów;Przychody;Przychody (waluta)",
                "2026-01;3;1234,50;PLN",
                "2026-02;1;-10,00;PLN",
                "",
                "Inwestycje",
                "Nazwa;Data zakupu;Ilość;Wartość;Wartość (waluta);Zysk (%)",
                "\"Spółka \"\"Żubr\"\"; S.A.\";2026-03-31;0,00000012;2500,00;USD;12,50",
                "Złoto;2026-04-01;2;;;",
                ""));
    }

    @Test
    void writesSingleTableWithoutTitle() {
        String csv = new String(writer.write(SampleReport.withIncomesOnly(Locale.ENGLISH)), StandardCharsets.UTF_8);

        assertThat(csv).startsWith("\uFEFFMiesiąc,Liczba wpisów,Przychody,Przychody (currency)\r\n2026-01,3,1234.50,PLN");
    }
}
