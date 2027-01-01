package com.monetra.monetra.report.infrastructure.writer;

import com.monetra.monetra.report.domain.model.ReportDocument;
import com.monetra.monetra.report.domain.model.ReportFormat;

/**
 * Turns a report into a file of one format. Implementations know the format only,
 * never a concrete report: columns and content come from the document.
 */
public interface ReportFileWriter {

    ReportFormat format();

    byte[] write(ReportDocument document);
}
