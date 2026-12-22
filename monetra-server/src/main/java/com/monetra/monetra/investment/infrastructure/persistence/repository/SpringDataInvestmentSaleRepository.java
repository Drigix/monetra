package com.monetra.monetra.investment.infrastructure.persistence.repository;

import com.monetra.monetra.investment.domain.model.InvestmentType;
import com.monetra.monetra.investment.infrastructure.persistence.entity.InvestmentSaleEntity;
import com.monetra.monetra.shared.domain.model.Currency;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * Spring Data access to {@link InvestmentSaleEntity}. Used only by {@link InvestmentSaleRepositoryAdapter}.
 * Every query is scoped to the owner ({@code userId}).
 */
public interface SpringDataInvestmentSaleRepository extends JpaRepository<InvestmentSaleEntity, UUID> {

    List<InvestmentSaleEntity> findAllByUserIdAndSaleDateBetweenOrderBySaleDateAsc(UUID userId, LocalDate from, LocalDate to);

    /**
     * Sums per month of the sale date; only months with sales are returned. Both bounds are included.
     */
    @Query("""
        SELECT EXTRACT(MONTH FROM s.saleDate) AS saleMonth,
               COUNT(s) AS count,
               SUM(s.purchaseValue) AS purchaseValue,
               SUM(s.saleValue) AS saleValue
          FROM InvestmentSaleEntity s
         WHERE s.userId = :userId AND s.currency = :currency
           AND s.saleDate BETWEEN :from AND :to
           AND s.type IN :types
         GROUP BY EXTRACT(MONTH FROM s.saleDate)
         ORDER BY EXTRACT(MONTH FROM s.saleDate)
        """)
    List<MonthTotalsRow> summarizeByMonths(@Param("userId") UUID userId,
                                           @Param("from") LocalDate from,
                                           @Param("to") LocalDate to,
                                           @Param("types") Collection<InvestmentType> types,
                                           @Param("currency") Currency currency);

    /** Interface projection of {@link #summarizeByMonths}; getters match the aliases of the query. */
    interface MonthTotalsRow {
        Integer getSaleMonth();

        long getCount();

        BigDecimal getPurchaseValue();

        BigDecimal getSaleValue();
    }
}
