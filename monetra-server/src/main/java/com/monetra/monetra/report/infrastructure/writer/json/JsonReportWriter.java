package com.monetra.monetra.report.infrastructure.writer.json;

import com.monetra.monetra.report.domain.model.ReportColumn;
import com.monetra.monetra.report.domain.model.ReportDocument;
import com.monetra.monetra.report.domain.model.ReportField;
import com.monetra.monetra.report.domain.model.ReportFormat;
import com.monetra.monetra.report.domain.model.ReportSection;
import com.monetra.monetra.report.domain.model.ReportTable;
import com.monetra.monetra.report.infrastructure.writer.ReportFileWriter;
import com.monetra.monetra.shared.domain.model.Money;
import org.springframework.stereotype.Component;
import tools.jackson.core.StreamWriteFeature;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Writes the report as data for other programs: property names are the column and field keys,
 * numbers are not rounded or formatted, dates are ISO.
 */
@Component
public class JsonReportWriter implements ReportFileWriter {

    /** Own mapper, so that the file does not change together with the REST API configuration. */
    private final JsonMapper mapper = JsonMapper.builder()
            .enable(SerializationFeature.INDENT_OUTPUT)
            .enable(StreamWriteFeature.WRITE_BIGDECIMAL_AS_PLAIN)
            .build();

    @Override
    public ReportFormat format() {
        return ReportFormat.JSON;
    }

    @Override
    public byte[] write(ReportDocument document) {
        Map<String, Object> period = new LinkedHashMap<>();
        period.put("from", document.period().from().toString());
        period.put("to", document.period().to().toString());

        Map<String, Object> root = new LinkedHashMap<>();
        root.put("title", document.title());
        root.put("period", period);
        root.put("generatedAt", document.generatedAt().toString());
        root.put("sections", document.sections().stream().map(JsonReportWriter::section).toList());
        return mapper.writeValueAsBytes(root);
    }

    private static Map<String, Object> section(ReportSection section) {
        Map<String, Object> json = new LinkedHashMap<>();
        json.put("key", section.key());
        json.put("title", section.title());
        if (!section.summary().isEmpty()) {
            Map<String, Object> summary = new LinkedHashMap<>();
            for (ReportField field : section.summary()) {
                summary.put(field.key(), value(field.value()));
            }
            json.put("summary", summary);
        }
        section.table().ifPresent(table -> {
            json.put("rows", table.rows().stream().map(row -> row(table.columns(), row)).toList());
            table.totals().ifPresent(totals -> json.put("totals", totals(table, totals.values())));
        });
        return json;
    }

    private static Map<String, Object> row(List<ReportColumn> columns, List<Object> cells) {
        Map<String, Object> json = new LinkedHashMap<>();
        for (int i = 0; i < cells.size(); i++) {
            json.put(columns.get(i).key(), value(cells.get(i)));
        }
        return json;
    }

    private static Map<String, Object> totals(ReportTable table, Map<String, Object> values) {
        Map<String, Object> json = new LinkedHashMap<>();
        for (ReportColumn column : table.columns()) {
            if (values.containsKey(column.key())) {
                json.put(column.key(), value(values.get(column.key())));
            }
        }
        return json;
    }

    private static Object value(Object value) {
        return switch (value) {
            case null -> null;
            case Money money -> {
                Map<String, Object> json = new LinkedHashMap<>();
                json.put("amount", money.amount());
                json.put("currency", money.currency().name());
                yield json;
            }
            case LocalDate date -> date.toString();
            case YearMonth month -> month.toString();
            default -> value;
        };
    }
}
