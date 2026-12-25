package com.monetra.monetra.investment.application.service;

import com.monetra.monetra.investment.application.port.in.GetInvestmentUseCase;
import com.monetra.monetra.investment.application.port.in.ListActiveInvestmentsUseCase;
import com.monetra.monetra.investment.application.port.in.ListInvestmentSalesUseCase;
import com.monetra.monetra.investment.application.port.in.SummarizeInvestmentSalesUseCase;
import com.monetra.monetra.investment.application.port.in.SummarizeInvestmentsUseCase;
import com.monetra.monetra.investment.application.port.out.InvestmentRepository;
import com.monetra.monetra.investment.application.port.out.InvestmentSaleRepository;
import com.monetra.monetra.investment.application.query.InterestInvestmentMonthlyValues;
import com.monetra.monetra.investment.application.query.InterestValuationRow;
import com.monetra.monetra.investment.application.query.InvestmentSaleView;
import com.monetra.monetra.investment.application.query.InvestmentTypeSummary;
import com.monetra.monetra.investment.application.query.InvestmentView;
import com.monetra.monetra.investment.application.query.MarketPositionSummary;
import com.monetra.monetra.investment.application.query.MarketTotals;
import com.monetra.monetra.investment.application.query.MonthlyInvestmentSaleSummary;
import com.monetra.monetra.investment.application.query.MonthlySaleTotals;
import com.monetra.monetra.investment.domain.exception.InvestmentNotFoundException;
import com.monetra.monetra.investment.domain.model.ForeignPriceAdjustment;
import com.monetra.monetra.investment.domain.model.InvestmentId;
import com.monetra.monetra.investment.domain.model.InvestmentType;
import com.monetra.monetra.shared.domain.exception.DomainValidationException;
import com.monetra.monetra.shared.domain.exception.InvalidDateRangeException;
import com.monetra.monetra.shared.domain.model.Currency;
import com.monetra.monetra.shared.domain.model.MonthRange;
import com.monetra.monetra.shared.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Read side of the investment module: investments and sold investments. Chart queries will be added here.
 */
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class InvestmentQueryService implements GetInvestmentUseCase,
        ListActiveInvestmentsUseCase,
        ListInvestmentSalesUseCase,
        SummarizeInvestmentSalesUseCase,
        SummarizeInvestmentsUseCase {

    static final int MIN_YEAR = 1900;
    static final int MAX_YEAR = 2100;

    private final InvestmentRepository investmentRepository;
    private final InvestmentSaleRepository saleRepository;
    private final Clock clock;
    private final ForeignPriceAdjustment foreignPriceAdjustment;

    @Override
    public InvestmentView get(UserId ownerId, InvestmentId investmentId) {
        return investmentRepository.findById(ownerId, investmentId)
                .map(investment -> InvestmentView.from(investment, LocalDate.now(clock), foreignPriceAdjustment))
                .orElseThrow(() -> new InvestmentNotFoundException(investmentId));
    }

    @Override
    public List<InvestmentView> listActive(UserId ownerId, LocalDate date) {
        return investmentRepository.findAllActiveAt(ownerId, date).stream()
                .map(investment -> InvestmentView.from(investment, date, foreignPriceAdjustment))
                .toList();
    }

    @Override
    public List<InvestmentSaleView> listSales(UserId ownerId, LocalDate from, LocalDate to) {
        if (from.isAfter(to)) {
            throw new InvalidDateRangeException(from, to);
        }
        return saleRepository.findAllSoldBetween(ownerId, from, to).stream()
                .map(InvestmentSaleView::from)
                .toList();
    }

    @Override
    public List<InvestmentTypeSummary> summarizeByType(UserId ownerId, Currency currency) {
        LocalDate today = LocalDate.now(clock);
        // EnumMap keeps the order of InvestmentType
        Map<InvestmentType, InvestmentTypeSummary> summaries = new EnumMap<>(InvestmentType.class);

        for (MarketTotals totals : investmentRepository.summarizeMarketAndNominalByType(ownerId, currency, today)) {
            summaries.put(totals.type(), InvestmentTypeSummary.of(
                    totals.type(), currency, totals.count(), totals.purchaseValue(), totals.currentValue()));
        }

        // Bonds and deposits are valued by the domain calculator, not in SQL
        Map<InvestmentType, List<InterestValuationRow>> interestByType = investmentRepository
                .findInterestValuations(ownerId, currency, today, today).stream()
                .collect(Collectors.groupingBy(InterestValuationRow::type));
        interestByType.forEach((type, rows) -> {
            BigDecimal purchaseValue = BigDecimal.ZERO;
            BigDecimal currentValue = BigDecimal.ZERO;
            for (InterestValuationRow row : rows) {
                purchaseValue = purchaseValue.add(row.valuation().principal().amount());
                currentValue = currentValue.add(row.valueAt(today).amount());
            }
            summaries.put(type, InvestmentTypeSummary.of(type, currency, rows.size(), purchaseValue, currentValue));
        });

        return List.copyOf(summaries.values());
    }

    @Override
    public List<MarketPositionSummary> summarizeMarketPositions(UserId ownerId, Currency currency) {
        return investmentRepository.summarizeMarketPositions(ownerId, currency, LocalDate.now(clock)).stream()
                .map(totals -> MarketPositionSummary.of(totals, currency))
                .toList();
    }

    @Override
    public List<InterestInvestmentMonthlyValues> summarizeInterestByMonth(UserId ownerId, int year, Currency currency) {
        validateYear(year);
        MonthRange range = MonthRange.year(year);
        List<YearMonth> months = range.months();
        return investmentRepository
                .findInterestValuations(ownerId, currency, range.from().atDay(1), range.to().atEndOfMonth()).stream()
                .map(row -> new InterestInvestmentMonthlyValues(
                        row.id(),
                        row.type(),
                        row.description(),
                        currency,
                        row.valuation().principal().amount(),
                        row.purchaseDate(),
                        row.valuation().maturityDate(),
                        months.stream().map(month -> monthValue(row, month)).toList()))
                .toList();
    }

    @Override
    public List<MonthlyInvestmentSaleSummary> summarizeByMonth(UserId ownerId, int year, InvestmentType type, Currency currency) {
        validateYear(year);
        MonthRange range = MonthRange.year(year);
        Set<InvestmentType> types = type != null ? EnumSet.of(type) : EnumSet.allOf(InvestmentType.class);
        Map<Integer, MonthlySaleTotals> totalsByMonth = saleRepository
                .summarizeByMonths(ownerId, range.from().atDay(1), range.to().atEndOfMonth(), types, currency).stream()
                .collect(Collectors.toMap(MonthlySaleTotals::month, Function.identity()));
        // The query returns only months with sales; the chart needs all 12
        return range.months().stream()
                .map(month -> {
                    MonthlySaleTotals totals = totalsByMonth.get(month.getMonthValue());
                    return totals == null
                            ? MonthlyInvestmentSaleSummary.of(month, currency, 0, BigDecimal.ZERO, BigDecimal.ZERO)
                            : MonthlyInvestmentSaleSummary.of(month, currency, totals.count(),
                                    totals.purchaseValue(), totals.saleValue());
                })
                .toList();
    }

    /** Value at the end of the month; null when the investment was not held in that month. */
    private static InterestInvestmentMonthlyValues.MonthValue monthValue(InterestValuationRow row, YearMonth month) {
        BigDecimal value = row.isActiveIn(month) ? row.valueAt(month.atEndOfMonth()).amount() : null;
        return new InterestInvestmentMonthlyValues.MonthValue(month, value);
    }

    private static void validateYear(int year) {
        if (year < MIN_YEAR || year > MAX_YEAR) {
            throw new DomainValidationException("investment.summary.year.range",
                    "Year must be between " + MIN_YEAR + " and " + MAX_YEAR);
        }
    }
}
