package com.monetra.monetra.settlement.application.port.out;

import com.monetra.monetra.settlement.application.query.MonthlySettlementTotals;
import com.monetra.monetra.settlement.application.query.YearlySettlementTotals;
import com.monetra.monetra.settlement.domain.model.Settlement;
import com.monetra.monetra.settlement.domain.model.SettlementId;
import com.monetra.monetra.settlement.domain.model.SettlementSeriesId;
import com.monetra.monetra.settlement.domain.model.SettlementSource;
import com.monetra.monetra.shared.domain.model.Currency;
import com.monetra.monetra.shared.domain.model.MonthRange;
import com.monetra.monetra.shared.domain.model.UserId;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Persistence of the {@link Settlement} aggregate. Every lookup is scoped to the owner,
 * so an entry of another user is never returned.
 */
public interface SettlementRepository {

    Settlement save(Settlement settlement);

    List<Settlement> saveAll(Collection<Settlement> settlements);

    Optional<Settlement> findById(UserId ownerId, SettlementId id);

    /**
     * All entries of the series, ordered by month.
     */
    List<Settlement> findAllBySeries(UserId ownerId, SettlementSeriesId seriesId);

    /**
     * Entries in the given months, ordered by month.
     */
    List<Settlement> findAllInRange(UserId ownerId, MonthRange range);

    /**
     * Entries whose description contains {@code text}, ignoring case. The text is matched literally.
     */
    List<Settlement> searchByDescription(UserId ownerId, String text);

    /**
     * Sums of incomes and expenses per month of the range, only in the given currency.
     * Months without entries are not returned.
     */
    List<MonthlySettlementTotals> summarizeByMonths(UserId ownerId, MonthRange range, Currency currency);

    /**
     * Sums of incomes and expenses per given year, only in the given currency.
     * Years without entries are not returned.
     */
    List<YearlySettlementTotals> summarizeByYears(UserId ownerId, List<Integer> years, Currency currency);

    /**
     * Used to record an investment sale only once.
     */
    boolean existsBySource(UserId ownerId, SettlementSource source);

    void delete(UserId ownerId, SettlementId id);

    void deleteAllBySeries(UserId ownerId, SettlementSeriesId seriesId);
}
