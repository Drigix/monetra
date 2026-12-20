package com.monetra.monetra.settlement.infrastructure.persistence.repository;

import com.monetra.monetra.settlement.domain.model.SettlementOrigin;
import com.monetra.monetra.settlement.infrastructure.persistence.entity.SettlementEntity;
import com.monetra.monetra.shared.domain.model.Currency;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data access to {@link SettlementEntity}. Used only by {@link SettlementRepositoryAdapter}.
 * Every query is scoped to the owner ({@code userId}).
 */
public interface SpringDataSettlementRepository extends JpaRepository<SettlementEntity, UUID> {

    Optional<SettlementEntity> findByIdAndUserId(UUID id, UUID userId);

    List<SettlementEntity> findAllByUserIdAndSeriesIdOrderByPeriodAsc(UUID userId, UUID seriesId);

    /** Both bounds are included. */
    List<SettlementEntity> findAllByUserIdAndPeriodBetweenOrderByPeriodAsc(UUID userId, LocalDate from, LocalDate to);

    boolean existsByUserIdAndOriginAndOriginRef(UUID userId, SettlementOrigin origin, UUID originRef);

    @Modifying
    @Query("DELETE FROM SettlementEntity s WHERE s.userId = :userId AND s.id = :id")
    int deleteByUserIdAndId(@Param("userId") UUID userId, @Param("id") UUID id);

    @Modifying
    @Query("DELETE FROM SettlementEntity s WHERE s.userId = :userId AND s.seriesId = :seriesId")
    int deleteByUserIdAndSeriesId(@Param("userId") UUID userId, @Param("seriesId") UUID seriesId);

    /**
     * Sums per month; only months with entries are returned. Both bounds are included.
     */
    @Query("""
        SELECT s.period AS period,
               SUM(CASE WHEN s.type = com.monetra.monetra.settlement.domain.model.SettlementType.IN
                        THEN s.amount ELSE 0 END) AS income,
               SUM(CASE WHEN s.type = com.monetra.monetra.settlement.domain.model.SettlementType.OUT
                        THEN s.amount ELSE 0 END) AS expense
          FROM SettlementEntity s
         WHERE s.userId = :userId AND s.currency = :currency AND s.period BETWEEN :from AND :to
         GROUP BY s.period
         ORDER BY s.period
        """)
    List<MonthTotalsRow> summarizeByMonths(@Param("userId") UUID userId,
                                           @Param("currency") Currency currency,
                                           @Param("from") LocalDate from,
                                           @Param("to") LocalDate to);

    /**
     * Sums per year; only years with entries are returned.
     */
    @Query("""
        SELECT EXTRACT(YEAR FROM s.period) AS summaryYear,
               SUM(CASE WHEN s.type = com.monetra.monetra.settlement.domain.model.SettlementType.IN
                        THEN s.amount ELSE 0 END) AS income,
               SUM(CASE WHEN s.type = com.monetra.monetra.settlement.domain.model.SettlementType.OUT
                        THEN s.amount ELSE 0 END) AS expense
          FROM SettlementEntity s
         WHERE s.userId = :userId AND s.currency = :currency AND EXTRACT(YEAR FROM s.period) IN :years
         GROUP BY EXTRACT(YEAR FROM s.period)
         ORDER BY EXTRACT(YEAR FROM s.period)
        """)
    List<YearTotalsRow> summarizeByYears(@Param("userId") UUID userId,
                                         @Param("years") List<Integer> years,
                                         @Param("currency") Currency currency);

    /** Interface projection of {@link #summarizeByMonths}; getters match the aliases of the query. */
    interface MonthTotalsRow {
        LocalDate getPeriod();

        BigDecimal getIncome();

        BigDecimal getExpense();
    }

    /** Interface projection of {@link #summarizeByYears}; getters match the aliases of the query. */
    interface YearTotalsRow {
        Integer getSummaryYear();

        BigDecimal getIncome();

        BigDecimal getExpense();
    }
}
