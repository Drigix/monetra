package com.monetra.monetra.investment.application.port.out;

import com.monetra.monetra.investment.application.query.InterestValuationRow;
import com.monetra.monetra.investment.application.query.MarketPositionTotals;
import com.monetra.monetra.investment.application.query.MarketTotals;
import com.monetra.monetra.investment.domain.model.Investment;
import com.monetra.monetra.investment.domain.model.InvestmentId;
import com.monetra.monetra.shared.domain.model.Currency;
import com.monetra.monetra.shared.domain.model.InstrumentCode;
import com.monetra.monetra.shared.domain.model.UserId;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Persistence of the {@link Investment} aggregate. Every lookup is scoped to the owner,
 * so an investment of another user is never returned.
 */
public interface InvestmentRepository {

    Investment save(Investment investment);

    List<Investment> saveAll(Collection<Investment> investments);

    Optional<Investment> findById(UserId ownerId, InvestmentId id);

    List<Investment> findAllByIds(UserId ownerId, Collection<InvestmentId> ids);

    /**
     * Investments without a maturity date or maturing on or after {@code date}, ordered by purchase date.
     */
    List<Investment> findAllActiveAt(UserId ownerId, LocalDate date);

    /**
     * Investments whose price comes from the given instrument.
     */
    List<Investment> findAllByInstrument(UserId ownerId, InstrumentCode code);

    /**
     * Sums per type of market and cash investments in the given currency bought on or before {@code activeAt}.
     * Bonds and deposits are not included, their value is calculated by {@code InterestCalculator}.
     * Types without investments are not returned.
     */
    List<MarketTotals> summarizeMarketAndNominalByType(UserId ownerId, Currency currency, LocalDate activeAt);

    /**
     * Market investments in the given currency bought on or before {@code activeAt}, grouped by type and
     * instrument (by description when there is no instrument), largest purchase value first.
     */
    List<MarketPositionTotals> summarizeMarketPositions(UserId ownerId, Currency currency, LocalDate activeAt);

    /**
     * Bonds and deposits in the given currency active at some day between {@code from} and {@code to}
     * (bought on or before {@code to} and maturing on or after {@code from}), ordered by purchase date.
     */
    List<InterestValuationRow> findInterestValuations(UserId ownerId, Currency currency, LocalDate from, LocalDate to);

    void delete(UserId ownerId, InvestmentId id);
}
