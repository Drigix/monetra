package com.monetra.monetra.investment.infrastructure.persistence.repository;

import com.monetra.monetra.investment.application.port.out.InvestmentRepository;
import com.monetra.monetra.investment.application.query.InterestValuationRow;
import com.monetra.monetra.investment.application.query.MarketPositionTotals;
import com.monetra.monetra.investment.application.query.MarketTotals;
import com.monetra.monetra.investment.domain.model.ForeignPriceAdjustment;
import com.monetra.monetra.investment.domain.model.InterestRate;
import com.monetra.monetra.investment.domain.model.InterestValuation;
import com.monetra.monetra.investment.domain.model.Investment;
import com.monetra.monetra.investment.domain.model.InvestmentId;
import com.monetra.monetra.investment.infrastructure.persistence.entity.InvestmentEntity;
import com.monetra.monetra.investment.infrastructure.persistence.mapper.InvestmentEntityMapper;
import com.monetra.monetra.shared.domain.model.Currency;
import com.monetra.monetra.shared.domain.model.InstrumentCode;
import com.monetra.monetra.shared.domain.model.Money;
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

    private final SpringDataInvestmentRepository springDataInvestmentRepository;
    private final InvestmentEntityMapper mapper;
    private final ForeignPriceAdjustment foreignPriceAdjustment;

    @Override
    public Investment save(Investment investment) {
        // Update the managed entity in place, so the version used for optimistic locking is kept
        InvestmentEntity entity = springDataInvestmentRepository.findById(investment.id().value())
                .map(existing -> {
                    mapper.copyToEntity(investment, existing);
                    return existing;
                })
                .orElseGet(() -> mapper.toNewEntity(investment));
        return mapper.toDomain(springDataInvestmentRepository.save(entity));
    }

    @Override
    public List<Investment> saveAll(Collection<Investment> toSave) {
        if (toSave.isEmpty()) {
            return List.of();
        }
        // One query for all existing entities instead of one per aggregate
        Map<UUID, InvestmentEntity> existing = springDataInvestmentRepository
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
        return springDataInvestmentRepository.saveAll(entities).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<Investment> findById(UserId ownerId, InvestmentId id) {
        return springDataInvestmentRepository.findByIdAndUserId(id.value(), ownerId.value()).map(mapper::toDomain);
    }

    @Override
    public List<Investment> findAllByIds(UserId ownerId, Collection<InvestmentId> ids) {
        if (ids.isEmpty()) {
            return List.of();
        }
        return springDataInvestmentRepository.findAllByUserIdAndIdIn(ownerId.value(), ids.stream().map(InvestmentId::value).toList())
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Investment> findAllActiveAt(UserId ownerId, LocalDate date) {
        return springDataInvestmentRepository.findAllActiveAt(ownerId.value(), date).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Investment> findAllByInstrument(UserId ownerId, InstrumentCode code) {
        return springDataInvestmentRepository.findAllByUserIdAndInstrumentCode(ownerId.value(), code.value())
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<MarketTotals> summarizeMarketAndNominalByType(UserId ownerId, Currency currency, LocalDate activeAt) {
        return springDataInvestmentRepository.summarizeMarketAndNominalByType(ownerId.value(), currency, activeAt,
                        foreignPriceAdjustment.factor()).stream()
                .map(row -> new MarketTotals(row.getType(), row.getCount(), row.getPurchaseValue(), row.getCurrentValue()))
                .toList();
    }

    @Override
    public List<MarketPositionTotals> summarizeMarketPositions(UserId ownerId, Currency currency, LocalDate activeAt) {
        return springDataInvestmentRepository.summarizeMarketPositions(ownerId.value(), currency, activeAt,
                        foreignPriceAdjustment.factor()).stream()
                .map(row -> new MarketPositionTotals(row.getType(), row.getInstrumentCode(), row.getLabel(),
                        row.getCount(), row.getPurchaseValue(), row.getCurrentValue()))
                .toList();
    }

    @Override
    public List<InterestValuationRow> findInterestValuations(UserId ownerId, Currency currency, LocalDate from, LocalDate to) {
        return springDataInvestmentRepository.findInterestValuations(ownerId.value(), currency, from, to).stream()
                .map(InvestmentRepositoryAdapter::toInterestValuationRow)
                .toList();
    }

    @Override
    public void delete(UserId ownerId, InvestmentId id) {
        springDataInvestmentRepository.deleteByUserIdAndId(ownerId.value(), id.value());
    }

    private static InterestValuationRow toInterestValuationRow(SpringDataInvestmentRepository.InterestValuationProjection row) {
        InterestValuation valuation = new InterestValuation(
                Money.of(row.getPurchaseValue(), row.getCurrency()),
                new InterestRate(row.getAnnualRate()),
                row.getCapitalization(),
                row.getMaturityDate());
        return new InterestValuationRow(new InvestmentId(row.getId()), row.getType(), row.getDescription(),
                row.getPurchaseDate(), valuation);
    }
}
