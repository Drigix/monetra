package com.monetra.monetra.marketdata.infrastructure.persistence.repository;

import com.monetra.monetra.marketdata.application.port.out.InstrumentRepository;
import com.monetra.monetra.marketdata.domain.model.Instrument;
import com.monetra.monetra.marketdata.domain.model.InstrumentId;
import com.monetra.monetra.marketdata.domain.model.InstrumentMarket;
import com.monetra.monetra.marketdata.domain.model.InstrumentType;
import com.monetra.monetra.marketdata.infrastructure.persistence.entity.InstrumentEntity;
import com.monetra.monetra.marketdata.infrastructure.persistence.mapper.InstrumentEntityMapper;
import com.monetra.monetra.shared.domain.model.InstrumentCode;
import com.monetra.monetra.shared.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Adapter of the {@link InstrumentRepository} out port. Translates between the domain aggregate and the JPA entity,
 * so no JPA type leaves the infrastructure layer.
 */
@Repository
@RequiredArgsConstructor
public class InstrumentRepositoryAdapter implements InstrumentRepository {

    private final SpringDataInstrumentRepository instruments;
    private final InstrumentEntityMapper mapper;

    @Override
    public Instrument save(Instrument instrument) {
        // Update the managed entity in place, so the version used for optimistic locking is kept
        InstrumentEntity entity = instruments.findById(instrument.id().value())
                .map(existing -> {
                    mapper.copyToEntity(instrument, existing);
                    return existing;
                })
                .orElseGet(() -> mapper.toNewEntity(instrument));
        return mapper.toDomain(instruments.save(entity));
    }

    @Override
    public List<Instrument> saveAll(Collection<Instrument> toSave) {
        if (toSave.isEmpty()) {
            return List.of();
        }
        Map<UUID, InstrumentEntity> existing = instruments
                .findAllById(toSave.stream().map(i -> i.id().value()).toList())
                .stream()
                .collect(Collectors.toMap(InstrumentEntity::getId, Function.identity()));
        List<InstrumentEntity> entities = toSave.stream()
                .map(instrument -> {
                    InstrumentEntity entity = existing.get(instrument.id().value());
                    if (entity == null) {
                        return mapper.toNewEntity(instrument);
                    }
                    mapper.copyToEntity(instrument, entity);
                    return entity;
                })
                .toList();
        return instruments.saveAll(entities).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<Instrument> findById(UserId ownerId, InstrumentId id) {
        return instruments.findByIdAndUserId(id.value(), ownerId.value()).map(mapper::toDomain);
    }

    @Override
    public List<Instrument> findAllByIds(UserId ownerId, Collection<InstrumentId> ids) {
        if (ids.isEmpty()) {
            return List.of();
        }
        return instruments.findAllByUserIdAndIdIn(ownerId.value(), ids.stream().map(InstrumentId::value).toList())
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Instrument> findAll(UserId ownerId, InstrumentType type) {
        List<InstrumentEntity> entities = type == null
                ? instruments.findAllByUserIdOrderByNameAsc(ownerId.value())
                : instruments.findAllByUserIdAndMarketInOrderByNameAsc(ownerId.value(), marketsOf(type));
        return entities.stream().map(mapper::toDomain).toList();
    }

    @Override
    public boolean existsByCode(UserId ownerId, InstrumentCode code) {
        return instruments.existsByUserIdAndCode(ownerId.value(), code.value());
    }

    @Override
    public void delete(UserId ownerId, InstrumentId id) {
        // The icon row is removed by ON DELETE CASCADE
        instruments.deleteByUserIdAndId(ownerId.value(), id.value());
    }

    private static List<InstrumentMarket> marketsOf(InstrumentType type) {
        return Arrays.stream(InstrumentMarket.values()).filter(market -> market.type() == type).toList();
    }
}
