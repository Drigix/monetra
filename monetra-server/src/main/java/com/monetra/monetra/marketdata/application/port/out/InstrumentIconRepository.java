package com.monetra.monetra.marketdata.application.port.out;

import com.monetra.monetra.marketdata.domain.model.IconContent;
import com.monetra.monetra.marketdata.domain.model.InstrumentId;

import java.util.Optional;

/**
 * Storage of uploaded icon files, kept apart from the instrument so lists do not load the bytes.
 * Not scoped to the owner: the caller always loads the instrument of the owner first.
 */
public interface InstrumentIconRepository {

    void save(InstrumentId id, IconContent content);

    Optional<IconContent> find(InstrumentId id);

    void delete(InstrumentId id);
}
