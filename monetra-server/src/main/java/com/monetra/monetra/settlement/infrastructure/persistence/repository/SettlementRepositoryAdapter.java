package com.monetra.monetra.settlement.infrastructure.persistence.repository;

import com.monetra.monetra.settlement.application.port.out.SettlementRepository;
import com.monetra.monetra.settlement.application.query.MonthlySettlementTotals;
import com.monetra.monetra.settlement.application.query.YearlySettlementTotals;
import com.monetra.monetra.settlement.domain.model.Settlement;
import com.monetra.monetra.settlement.domain.model.SettlementId;
import com.monetra.monetra.settlement.domain.model.SettlementSeriesId;
import com.monetra.monetra.settlement.domain.model.SettlementSource;
import com.monetra.monetra.settlement.infrastructure.persistence.entity.SettlementEntity;
import com.monetra.monetra.settlement.infrastructure.persistence.mapper.SettlementEntityMapper;
import com.monetra.monetra.shared.domain.model.Currency;
import com.monetra.monetra.shared.domain.model.MonthRange;
import com.monetra.monetra.shared.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Adapter of the {@link SettlementRepository} out port. Translates between the domain aggregate and the JPA entity,
 * so no JPA type leaves the infrastructure layer.
 */
@Repository
@RequiredArgsConstructor
public class SettlementRepositoryAdapter implements SettlementRepository {

    private final SpringDataSettlementRepository settlements;
    private final SettlementEntityMapper mapper;

    @Override
    public Settlement save(Settlement settlement) {
        // Update the managed entity in place, so the version used for optimistic locking is kept
        SettlementEntity entity = settlements.findById(settlement.id().value())
                .map(existing -> {
                    mapper.copyToEntity(settlement, existing);
                    return existing;
                })
                .orElseGet(() -> mapper.toNewEntity(settlement));
        return mapper.toDomain(settlements.save(entity));
    }

    @Override
    public List<Settlement> saveAll(Collection<Settlement> toSave) {
        if (toSave.isEmpty()) {
            return List.of();
        }
        // One query for all existing entities instead of one per aggregate
        Map<UUID, SettlementEntity> existing = settlements
                .findAllById(toSave.stream().map(s -> s.id().value()).toList())
                .stream()
                .collect(Collectors.toMap(SettlementEntity::getId, Function.identity()));
        List<SettlementEntity> entities = toSave.stream()
                .map(settlement -> {
                    SettlementEntity entity = existing.get(settlement.id().value());
                    if (entity == null) {
                        return mapper.toNewEntity(settlement);
                    }
                    mapper.copyToEntity(settlement, entity);
                    return entity;
                })
                .toList();
        return settlements.saveAll(entities).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<Settlement> findById(UserId ownerId, SettlementId id) {
        return settlements.findByIdAndUserId(id.value(), ownerId.value()).map(mapper::toDomain);
    }

    @Override
    public List<Settlement> findAllBySeries(UserId ownerId, SettlementSeriesId seriesId) {
        return settlements.findAllByUserIdAndSeriesIdOrderByPeriodAsc(ownerId.value(), seriesId.value())
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Settlement> findAllInRange(UserId ownerId, MonthRange range) {
        return settlements.findAllByUserIdAndPeriodBetweenOrderByPeriodAsc(
                        ownerId.value(),
                        SettlementEntityMapper.toDate(range.from()),
                        SettlementEntityMapper.toDate(range.to()))
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Settlement> searchByDescription(UserId ownerId, String text) {
        // TODO - not to implement for now
        return List.of();
    }

    @Override
    public List<MonthlySettlementTotals> summarizeByMonths(UserId ownerId, MonthRange range, Currency currency) {
        return settlements.summarizeByMonths(
                        ownerId.value(),
                        currency,
                        SettlementEntityMapper.toDate(range.from()),
                        SettlementEntityMapper.toDate(range.to()))
                .stream()
                .map(row -> new MonthlySettlementTotals(
                        SettlementEntityMapper.toYearMonth(row.getPeriod()), row.getIncome(), row.getExpense()))
                .toList();
    }

    @Override
    public List<YearlySettlementTotals> summarizeByYears(UserId ownerId, List<Integer> years, Currency currency) {
        if (years.isEmpty()) {
            return List.of();
        }
        return settlements.summarizeByYears(ownerId.value(), years, currency).stream()
                .map(row -> new YearlySettlementTotals(row.getSummaryYear(), row.getIncome(), row.getExpense()))
                .toList();
    }

    @Override
    public boolean existsBySource(UserId ownerId, SettlementSource source) {
        // A manual entry has no reference, so it can never be a duplicate of another one
        return source.referenceValue()
                .map(ref -> settlements.existsByUserIdAndOriginAndOriginRef(ownerId.value(), source.origin(), ref))
                .orElse(false);
    }

    @Override
    public void delete(UserId ownerId, SettlementId id) {
        settlements.deleteByUserIdAndId(ownerId.value(), id.value());
    }

    @Override
    public void deleteAllBySeries(UserId ownerId, SettlementSeriesId seriesId) {
        settlements.deleteByUserIdAndSeriesId(ownerId.value(), seriesId.value());
    }
}
