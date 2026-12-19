package com.monetra.monetra.investment.infrastructure.persistence.repository;

import com.monetra.monetra.investment.application.port.out.InvestmentRepository;
import com.monetra.monetra.investment.domain.model.InstrumentCode;
import com.monetra.monetra.investment.domain.model.Investment;
import com.monetra.monetra.investment.domain.model.InvestmentId;
import com.monetra.monetra.investment.infrastructure.persistence.entity.InvestmentEntity;
import com.monetra.monetra.investment.infrastructure.persistence.mapper.InvestmentEntityMapper;
import com.monetra.monetra.shared.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Adapter of the {@link InvestmentRepository} out port. Translates between the domain aggregate and the JPA entity,
 * so no JPA type leaves the infrastructure layer.
 */
@Repository
@RequiredArgsConstructor
public class InvestmentRepositoryAdapter implements InvestmentRepository {

    private final SpringDataInvestmentRepository investments;
    private final InvestmentEntityMapper mapper;

    @Override
    public Investment save(Investment investment) {
        // Update the managed entity in place, so the version used for optimistic locking is kept
        InvestmentEntity entity = investments.findById(investment.id().value())
                .map(existing -> {
                    mapper.copyToEntity(investment, existing);
                    return existing;
                })
                .orElseGet(() -> mapper.toNewEntity(investment));
        return mapper.toDomain(investments.save(entity));
    }

    @Override
    public List<Investment> saveAll(Collection<Investment> toSave) {
        if (toSave.isEmpty()) {
            return List.of();
        }
        // One query for all existing entities instead of one per aggregate
        Map<UUID, InvestmentEntity> existing = investments
                .findAllById(toSave.stream().map(i -> i.id().value()).toList())
                .stream()
                .collect(Collectors.toMap(InvestmentEntity::getId, Function.identity()));
        List<InvestmentEntity> entities = toSave.stream()
                .map(investment -> {
                    InvestmentEntity entity = existing.get(investment.id().value());
                    if (entity == null) {
                        return mapper.toNewEntity(investment);
                    }
                    mapper.copyToEntity(investment, entity);
                    return entity;
                })
                .toList();
        return investments.saveAll(entities).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<Investment> findById(UserId ownerId, InvestmentId id) {
        return investments.findByIdAndUserId(id.value(), ownerId.value()).map(mapper::toDomain);
    }

    @Override
    public List<Investment> findAllByIds(UserId ownerId, Collection<InvestmentId> ids) {
        if (ids.isEmpty()) {
            return List.of();
        }
        return investments.findAllByUserIdAndIdIn(ownerId.value(), ids.stream().map(InvestmentId::value).toList())
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Investment> findAllActiveAt(UserId ownerId, LocalDate date) {
        return investments.findAllActiveAt(ownerId.value(), date).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Investment> findAllByInstrument(UserId ownerId, InstrumentCode code) {
        return investments.findAllByUserIdAndInstrumentCode(ownerId.value(), code.value())
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public void delete(UserId ownerId, InvestmentId id) {
        investments.deleteByUserIdAndId(ownerId.value(), id.value());
    }
}
