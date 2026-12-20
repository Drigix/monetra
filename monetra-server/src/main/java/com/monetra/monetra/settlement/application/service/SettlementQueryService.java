package com.monetra.monetra.settlement.application.service;

import com.monetra.monetra.settlement.application.port.in.GetSettlementUseCase;
import com.monetra.monetra.settlement.application.port.in.ListSettlementsUseCase;
import com.monetra.monetra.settlement.application.port.in.SearchSettlementsUseCase;
import com.monetra.monetra.settlement.application.port.in.SummarizeSettlementsUseCase;
import com.monetra.monetra.settlement.application.port.out.SettlementRepository;
import com.monetra.monetra.settlement.application.query.MonthlySettlementSummary;
import com.monetra.monetra.settlement.application.query.MonthlySettlementTotals;
import com.monetra.monetra.settlement.application.query.SettlementView;
import com.monetra.monetra.settlement.application.query.YearlySettlementSummary;
import com.monetra.monetra.settlement.application.query.YearlySettlementTotals;
import com.monetra.monetra.settlement.domain.exception.SettlementNotFoundException;
import com.monetra.monetra.settlement.domain.model.SettlementId;
import com.monetra.monetra.shared.domain.exception.DomainValidationException;
import com.monetra.monetra.shared.domain.model.Currency;
import com.monetra.monetra.shared.domain.model.MonthRange;
import com.monetra.monetra.shared.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Read side of the settlement module, including the grouped sums used by the charts.
 */
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class SettlementQueryService implements GetSettlementUseCase,
        ListSettlementsUseCase,
        SearchSettlementsUseCase,
        SummarizeSettlementsUseCase {

    static final int MIN_YEAR = 1900;
    static final int MAX_YEAR = 2100;
    /** Limits the year-over-year comparison, so one request cannot ask for an unbounded list. */
    static final int MAX_YEARS = 20;

    private final SettlementRepository settlementRepository;

    @Override
    public SettlementView get(UserId ownerId, SettlementId settlementId) {
        return settlementRepository.findById(ownerId, settlementId)
                .map(SettlementView::from)
                .orElseThrow(() -> new SettlementNotFoundException(settlementId));
    }

    @Override
    public List<SettlementView> list(UserId ownerId, MonthRange range) {
        return settlementRepository.findAllInRange(ownerId, range).stream()
                .map(SettlementView::from)
                .toList();
    }

    @Override
    public List<MonthlySettlementSummary> summarizeByMonth(UserId ownerId, int year, Currency currency) {
        validateYear(year);
        MonthRange range = MonthRange.year(year);
        Map<YearMonth, MonthlySettlementTotals> totalsByMonth = settlementRepository
                .summarizeByMonths(ownerId, range, currency).stream()
                .collect(Collectors.toMap(MonthlySettlementTotals::period, Function.identity()));
        // The query returns only months with entries; the chart needs all 12
        return range.months().stream()
                .map(month -> {
                    MonthlySettlementTotals totals = totalsByMonth.get(month);
                    return totals == null
                            ? MonthlySettlementSummary.of(month, currency, BigDecimal.ZERO, BigDecimal.ZERO)
                            : MonthlySettlementSummary.of(month, currency, orZero(totals.income()), orZero(totals.expense()));
                })
                .toList();
    }

    @Override
    public List<YearlySettlementSummary> summarizeByYear(UserId ownerId, List<Integer> years, Currency currency) {
        List<Integer> distinctYears = years == null ? List.of() : years.stream()
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .toList();
        if (distinctYears.isEmpty()) {
            throw new DomainValidationException("settlement.summary.years.empty", "At least one year must be given");
        }
        if (distinctYears.size() > MAX_YEARS) {
            throw new DomainValidationException("settlement.summary.years.too-many",
                    "At most " + MAX_YEARS + " years can be compared");
        }
        distinctYears.forEach(SettlementQueryService::validateYear);

        Map<Integer, YearlySettlementTotals> totalsByYear = settlementRepository
                .summarizeByYears(ownerId, distinctYears, currency).stream()
                .collect(Collectors.toMap(YearlySettlementTotals::year, Function.identity()));
        // Years without entries are shown as zero, so every requested year is on the chart
        return distinctYears.stream()
                .map(year -> {
                    YearlySettlementTotals totals = totalsByYear.get(year);
                    return totals == null
                            ? YearlySettlementSummary.of(year, currency, BigDecimal.ZERO, BigDecimal.ZERO)
                            : YearlySettlementSummary.of(year, currency, orZero(totals.income()), orZero(totals.expense()));
                })
                .toList();
    }

    @Override
    public List<SettlementView> search(UserId ownerId, String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        return settlementRepository.searchByDescription(ownerId, text.trim()).stream()
                .map(SettlementView::from)
                .toList();
    }

    private static void validateYear(int year) {
        if (year < MIN_YEAR || year > MAX_YEAR) {
            throw new DomainValidationException("settlement.summary.year.range",
                    "Year must be between " + MIN_YEAR + " and " + MAX_YEAR);
        }
    }

    private static BigDecimal orZero(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }
}
