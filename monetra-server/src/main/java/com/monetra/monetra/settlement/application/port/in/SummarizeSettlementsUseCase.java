package com.monetra.monetra.settlement.application.port.in;

import com.monetra.monetra.settlement.application.query.MonthlySettlementSummary;
import com.monetra.monetra.settlement.application.query.YearlySettlementSummary;
import com.monetra.monetra.shared.domain.model.Currency;
import com.monetra.monetra.shared.domain.model.UserId;

import java.util.List;

/**
 * Grouped sums of incomes and expenses for charts. Only entries in the given currency are counted,
 * amounts in other currencies are not converted.
 */
public interface SummarizeSettlementsUseCase {

    /**
     * Sums of every month of the year, always 12 entries in ascending order (zero for months without entries).
     */
    List<MonthlySettlementSummary> summarizeByMonth(UserId ownerId, int year, Currency currency);

    /**
     * Sums of every given year, one entry per distinct year in ascending order (zero for years without entries).
     */
    List<YearlySettlementSummary> summarizeByYear(UserId ownerId, List<Integer> years, Currency currency);
}
