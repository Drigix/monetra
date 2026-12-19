package com.monetra.monetra.marketdata.domain.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Marks that an instrument has an uploaded icon. The file itself is stored separately
 * (see {@link IconContent}); {@code uploadedAt} lets the client bust its image cache.
 */
public record InstrumentIcon(IconContentType contentType, Instant uploadedAt) {

    public InstrumentIcon {
        Objects.requireNonNull(contentType, "contentType");
        Objects.requireNonNull(uploadedAt, "uploadedAt");
    }
}
