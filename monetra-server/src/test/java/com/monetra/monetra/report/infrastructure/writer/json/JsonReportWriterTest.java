package com.monetra.monetra.report.infrastructure.writer.json;

import com.monetra.monetra.report.infrastructure.writer.SampleReport;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

class JsonReportWriterTest {

    @Test
    void writesRawValuesUnderColumnKeys() {
        byte[] file = new JsonReportWriter().write(SampleReport.create(Locale.of("pl")));

        JsonNode json = new JsonMapper().readTree(file);
        assertThat(json.at("/period/from").asString()).isEqualTo("2026-01");
        assertThat(json.at("/generatedAt").asString()).isEqualTo("2027-01-01T12:30");
        assertThat(json.at("/sections/0/summary/balance/currency").asString()).isEqualTo("PLN");
        assertThat(json.at("/sections/0/rows/0/month").asString()).isEqualTo("2026-01");
        assertThat(json.at("/sections/0/rows/0/entries").isIntegralNumber()).isTrue();
        assertThat(json.at("/sections/0/totals").propertyNames()).containsExactly("income");
        assertThat(json.at("/sections/1/rows/0/purchased").asString()).isEqualTo("2026-03-31");
        assertThat(json.at("/sections/1/rows/1/value").isNull()).isTrue();
        assertThat(json.at("/sections/1").has("totals")).isFalse();
        assertThat(new String(file, StandardCharsets.UTF_8)).contains("1234.50", "0.00000012");
    }
}
