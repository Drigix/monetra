package com.monetra.monetra.settlement.application.service;

import com.monetra.monetra.settlement.application.port.in.DeleteSettlementUseCase;
import com.monetra.monetra.settlement.application.port.in.RecordInvestmentSaleSettlementCommand;
import com.monetra.monetra.settlement.application.port.in.RecordInvestmentSaleSettlementUseCase;
import com.monetra.monetra.settlement.application.port.in.RecordSettlementCommand;
import com.monetra.monetra.settlement.application.port.in.RecordSettlementUseCase;
import com.monetra.monetra.settlement.application.port.in.UpdateScope;
import com.monetra.monetra.settlement.application.port.in.UpdateSettlementCommand;
import com.monetra.monetra.settlement.application.port.in.UpdateSettlementUseCase;
import com.monetra.monetra.settlement.application.port.out.SettlementCategoryRepository;
import com.monetra.monetra.settlement.application.port.out.SettlementRepository;
import com.monetra.monetra.settlement.application.query.SettlementView;
import com.monetra.monetra.settlement.domain.exception.SettlementCategoryNotFoundException;
import com.monetra.monetra.settlement.domain.exception.SettlementNotFoundException;
import com.monetra.monetra.settlement.domain.model.Settlement;
import com.monetra.monetra.settlement.domain.model.SettlementCategoryId;
import com.monetra.monetra.settlement.domain.model.SettlementId;
import com.monetra.monetra.settlement.domain.model.SettlementSeriesId;
import com.monetra.monetra.settlement.domain.model.SettlementSource;
import com.monetra.monetra.shared.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Write side of the settlement module. Every use case runs in one transaction,
 * so a series is always created, changed or deleted as a whole.
 */
@Service
@Transactional
@RequiredArgsConstructor
public class SettlementCommandService implements RecordSettlementUseCase,
        UpdateSettlementUseCase,
        DeleteSettlementUseCase,
        RecordInvestmentSaleSettlementUseCase {

    private final SettlementRepository settlementRepository;
    private final SettlementCategoryRepository settlementCategoryRepository;
    private final Clock clock;

    @Override
    public List<SettlementView> record(RecordSettlementCommand command) {
        requireAvailableCategory(command.ownerId(), command.categoryId());
        Instant now = Instant.now(clock);
        SettlementSeriesId seriesId = command.range().isSingleMonth() ? null : SettlementSeriesId.newId();
        List<Settlement> settlements = command.range().months().stream()
                .map(month -> Settlement.record(
                        command.ownerId(),
                        seriesId,
                        command.categoryId(),
                        command.type(),
                        month,
                        command.description(),
                        command.link(),
                        command.amount(),
                        now))
                .toList();
        return settlementRepository.saveAll(settlements).stream()
                .map(SettlementView::from)
                .toList();
    }

    @Override
    public SettlementView update(UpdateSettlementCommand command) {
        Settlement target = load(command.ownerId(), command.settlementId());
        requireAvailableCategory(command.ownerId(), command.categoryId());
        Instant now = Instant.now(clock);
        return switch (command.scope()) {
            case SINGLE -> updateSingle(target, command, now);
            case SERIES -> updateSeries(target, command, now);
        };
    }

    @Override
    public void delete(UserId ownerId, SettlementId settlementId, UpdateScope scope) {
        Settlement target = load(ownerId, settlementId);
        target.ensureEditable();
        Optional<SettlementSeriesId> seriesId = target.seriesId();
        if (scope == UpdateScope.SERIES && seriesId.isPresent()) {
            settlementRepository.deleteAllBySeries(ownerId, seriesId.get());
        } else {
            settlementRepository.delete(ownerId, settlementId);
        }
    }

    @Override
    public Optional<SettlementView> recordInvestmentSale(RecordInvestmentSaleSettlementCommand command) {
        SettlementSource source = SettlementSource.investmentSale(command.saleId());
        if (settlementRepository.existsBySource(command.ownerId(), source)) {
            return Optional.empty();
        }
        return Settlement.fromInvestmentSale(
                        command.ownerId(),
                        command.saleId(),
                        command.soldIn(),
                        command.description(),
                        command.link(),
                        command.purchaseValue(),
                        command.saleValue(),
                        Instant.now(clock))
                .map(settlementRepository::save)
                .map(SettlementView::from);
    }

    private SettlementView updateSingle(Settlement target, UpdateSettlementCommand command, Instant now) {
        target.revise(command.description(), command.link(), command.amount(), now);
        target.changeCategory(command.categoryId(), now);
        target.moveTo(command.range().from(), now);
        return SettlementView.from(settlementRepository.save(target));
    }

    /**
     * Existing entries of the series inside the range get the new values, missing months are created
     * with the type of the selected entry. Entries outside the range are kept, as in the old application.
     */
    private SettlementView updateSeries(Settlement target, UpdateSettlementCommand command, Instant now) {
        target.ensureEditable();
        SettlementSeriesId seriesId = target.seriesId().orElseGet(() -> {
            SettlementSeriesId newSeriesId = SettlementSeriesId.newId();
            target.joinSeries(newSeriesId, now);
            return newSeriesId;
        });

        Map<YearMonth, Settlement> byMonth = settlementRepository.findAllBySeries(command.ownerId(), seriesId)
                .stream()
                .collect(Collectors.toMap(Settlement::period, Function.identity()));
        // Use the loaded target, so a series id assigned above is saved with it
        byMonth.put(target.period(), target);

        List<Settlement> toSave = new ArrayList<>();
        for (YearMonth month : command.range().months()) {
            Settlement existing = byMonth.get(month);
            if (existing != null) {
                existing.applySeriesChange(command.description(), command.link(), command.amount(), now);
                existing.changeCategory(command.categoryId(), now);
                toSave.add(existing);
            } else {
                toSave.add(Settlement.record(command.ownerId(), seriesId, command.categoryId(), target.type(), month,
                        command.description(), command.link(), command.amount(), now));
            }
        }
        if (!toSave.contains(target)) {
            toSave.add(target);
        }

        return settlementRepository.saveAll(toSave).stream()
                .filter(target::equals)
                .findFirst()
                .map(SettlementView::from)
                .orElseThrow();
    }

    /**
     * The foreign key only checks that the category exists, not that the user may use it.
     */
    private void requireAvailableCategory(UserId ownerId, SettlementCategoryId categoryId) {
        if (categoryId != null && settlementCategoryRepository.findById(ownerId, categoryId).isEmpty()) {
            throw new SettlementCategoryNotFoundException(categoryId);
        }
    }

    private Settlement load(UserId ownerId, SettlementId id) {
        return settlementRepository.findById(ownerId, id)
                .orElseThrow(() -> new SettlementNotFoundException(id));
    }
}
