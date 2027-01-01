package com.monetra.monetra.report.domain.model;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class ReportTableTest {

    private static ReportTable.Builder<String> names() {
        return ReportTable.of(List.of("gold")).column("name", "Name", ReportValueType.TEXT, name -> name);
    }

    @Test
    void readsCellsInColumnOrder() {
        ReportTable table = names()
                .column("length", "Length", ReportValueType.INTEGER, name -> (long) name.length())
                .column("note", "Note", ReportValueType.TEXT, name -> null)
                .build();

        assertThat(table.rows()).hasSize(1);
        assertThat(table.rows().getFirst()).containsExactly("gold", 4L, null);
    }

    @Test
    void rejectsValueOfAnotherType() {
        ReportTable.Builder<String> builder = names()
                .column("value", "Value", ReportValueType.MONEY, name -> name);

        assertThatIllegalArgumentException().isThrownBy(builder::build).withMessageContaining("'value'");
    }

    @Test
    void rejectsMissingAndDuplicatedColumns() {
        assertThatIllegalArgumentException().isThrownBy(ReportTable.of(List.of("gold"))::build);
        assertThatIllegalArgumentException()
                .isThrownBy(names().column("name", "Again", ReportValueType.TEXT, name -> name)::build);
    }

    @Test
    void rejectsTotalsThatDoNotFitTheColumns() {
        assertThatIllegalArgumentException()
                .isThrownBy(names().totals(new ReportTotals("Total", Map.of("unknown", 1L)))::build);
        assertThatIllegalArgumentException()
                .isThrownBy(names().totals(new ReportTotals("Total", Map.of("name", "x")))::build);
    }
}
