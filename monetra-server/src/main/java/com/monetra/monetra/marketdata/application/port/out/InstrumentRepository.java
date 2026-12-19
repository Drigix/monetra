package com.monetra.monetra.marketdata.application.port.out;

import com.monetra.monetra.marketdata.domain.model.Instrument;
import com.monetra.monetra.marketdata.domain.model.InstrumentId;
import com.monetra.monetra.marketdata.domain.model.InstrumentType;
import com.monetra.monetra.shared.domain.model.InstrumentCode;
import com.monetra.monetra.shared.domain.model.UserId;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Persistence of the {@link Instrument} aggregate. Every lookup is scoped to the owner,
 * so an instrument of another user is never returned.
 */
public interface InstrumentRepository {

    Instrument save(Instrument instrument);

    List<Instrument> saveAll(Collection<Instrument> instruments);

    Optional<Instrument> findById(UserId ownerId, InstrumentId id);

    List<Instrument> findAllByIds(UserId ownerId, Collection<InstrumentId> ids);

    /**
     * @param type optional, {@code null} = every type; ordered by name
     */
    List<Instrument> findAll(UserId ownerId, InstrumentType type);

    boolean existsByCode(UserId ownerId, InstrumentCode code);

    /**
     * Removes the instrument together with its icon.
     */
    void delete(UserId ownerId, InstrumentId id);
}
