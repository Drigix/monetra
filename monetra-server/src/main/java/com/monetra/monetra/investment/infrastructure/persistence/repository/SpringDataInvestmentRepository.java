package com.monetra.monetra.investment.infrastructure.persistence.repository;

import com.monetra.monetra.investment.domain.model.CapitalizationPeriod;
import com.monetra.monetra.investment.domain.model.InvestmentType;
import com.monetra.monetra.investment.infrastructure.persistence.entity.InvestmentEntity;
import com.monetra.monetra.shared.domain.model.Currency;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data access to {@link InvestmentEntity}. Used only by {@link InvestmentRepositoryAdapter}.
 * Every query is scoped to the owner ({@code userId}).
 */
public interface SpringDataInvestmentRepository extends JpaRepository<InvestmentEntity, UUID> {

    Optional<InvestmentEntity> findByIdAndUserId(UUID id, UUID userId);

    List<InvestmentEntity> findAllByUserIdAndIdIn(UUID userId, Collection<UUID> ids);

    /**
     * Investments without a maturity date or maturing on or after {@code date}.
     */
    @Query("""
            SELECT i FROM InvestmentEntity i
            WHERE i.userId = :userId
              AND i.purchaseDate <= :date
              AND (i.maturityDate IS NULL OR i.maturityDate >= :date)
            ORDER BY i.purchaseDate ASC
            """)
    List<InvestmentEntity> findAllActiveAt(@Param("userId") UUID userId, @Param("date") LocalDate date);

    List<InvestmentEntity> findAllByUserIdAndInstrumentCode(UUID userId, String instrumentCode);

    /**
     * Sums per type of market and cash investments bought on or before {@code date}. The current value of a
     * market investment is {@code purchaseValue * lastUnitPrice / averagePurchasePrice}, without a quote (and for
     * cash) it is the purchase value. Bonds and deposits are not included.
     */
    @Query("""
        SELECT i.type AS type,
               COUNT(i) AS count,
               SUM(i.purchaseValue) AS purchaseValue,
               SUM(CASE WHEN i.lastUnitPrice IS NULL THEN i.purchaseValue
                        WHEN i.priceCurrency <> i.currency
                            THEN i.purchaseValue * i.lastUnitPrice * :foreignPriceFactor / i.averagePurchasePrice
                        ELSE i.purchaseValue * i.lastUnitPrice / i.averagePurchasePrice END) AS currentValue
          FROM InvestmentEntity i
         WHERE i.userId = :userId AND i.currency = :currency AND i.purchaseDate <= :date
           AND i.type NOT IN (com.monetra.monetra.investment.domain.model.InvestmentType.BONDS, com.monetra.monetra.investment.domain.model.InvestmentType.DEPOSIT)
         GROUP BY i.type
         ORDER BY i.type
        """)
    List<TypeTotalsRow> summarizeMarketAndNominalByType(@Param("userId") UUID userId,
                                                        @Param("currency") Currency currency,
                                                        @Param("date") LocalDate date,
                                                        @Param("foreignPriceFactor") BigDecimal foreignPriceFactor);

    /**
     * Market investments bought on or before {@code date}, grouped by type and instrument; investments without
     * an instrument are grouped by description. Largest purchase value first.
     */
    @Query("""
        SELECT i.type AS type,
               i.instrumentCode AS instrumentCode,
               MIN(i.description) AS label,
               COUNT(i) AS count,
               SUM(i.purchaseValue) AS purchaseValue,
               SUM(CASE WHEN i.lastUnitPrice IS NULL THEN i.purchaseValue
                        WHEN i.priceCurrency <> i.currency
                            THEN i.purchaseValue * i.lastUnitPrice * :foreignPriceFactor / i.averagePurchasePrice
                        ELSE i.purchaseValue * i.lastUnitPrice / i.averagePurchasePrice END) AS currentValue
          FROM InvestmentEntity i
         WHERE i.userId = :userId AND i.currency = :currency AND i.purchaseDate <= :date
           AND i.type IN (com.monetra.monetra.investment.domain.model.InvestmentType.STOCK, com.monetra.monetra.investment.domain.model.InvestmentType.CRYPTO, com.monetra.monetra.investment.domain.model.InvestmentType.GOLD, com.monetra.monetra.investment.domain.model.InvestmentType.SILVER)
         GROUP BY i.type, i.instrumentCode, CASE WHEN i.instrumentCode IS NULL THEN i.description END
         ORDER BY SUM(i.purchaseValue) DESC
        """)
    List<PositionTotalsRow> summarizeMarketPositions(@Param("userId") UUID userId,
                                                     @Param("currency") Currency currency,
                                                     @Param("date") LocalDate date,
                                                     @Param("foreignPriceFactor") BigDecimal foreignPriceFactor);

    /**
     * Fields needed to value bonds and deposits active at some day between {@code from} and {@code to}.
     */
    @Query("""
        SELECT i.id AS id,
               i.type AS type,
               i.description AS description,
               i.currency AS currency,
               i.purchaseValue AS purchaseValue,
               i.annualRate AS annualRate,
               i.capitalization AS capitalization,
               i.purchaseDate AS purchaseDate,
               i.maturityDate AS maturityDate
          FROM InvestmentEntity i
         WHERE i.userId = :userId AND i.currency = :currency
           AND i.type IN (com.monetra.monetra.investment.domain.model.InvestmentType.BONDS, com.monetra.monetra.investment.domain.model.InvestmentType.DEPOSIT)
           AND i.purchaseDate <= :to AND i.maturityDate >= :from
         ORDER BY i.purchaseDate, i.id
        """)
    List<InterestValuationProjection> findInterestValuations(@Param("userId") UUID userId,
                                                             @Param("currency") Currency currency,
                                                             @Param("from") LocalDate from,
                                                             @Param("to") LocalDate to);

    @Modifying
    @Query("DELETE FROM InvestmentEntity i WHERE i.userId = :userId AND i.id = :id")
    int deleteByUserIdAndId(@Param("userId") UUID userId, @Param("id") UUID id);

    /** Interface projection of {@link #summarizeMarketAndNominalByType}; getters match the aliases of the query. */
    interface TypeTotalsRow {
        InvestmentType getType();

        long getCount();

        BigDecimal getPurchaseValue();

        BigDecimal getCurrentValue();
    }

    /** Interface projection of {@link #summarizeMarketPositions}; getters match the aliases of the query. */
    interface PositionTotalsRow {
        InvestmentType getType();

        String getInstrumentCode();

        String getLabel();

        long getCount();

        BigDecimal getPurchaseValue();

        BigDecimal getCurrentValue();
    }

    /** Interface projection of {@link #findInterestValuations}; getters match the aliases of the query. */
    interface InterestValuationProjection {
        UUID getId();

        InvestmentType getType();

        String getDescription();

        Currency getCurrency();

        BigDecimal getPurchaseValue();

        BigDecimal getAnnualRate();

        CapitalizationPeriod getCapitalization();

        LocalDate getPurchaseDate();

        LocalDate getMaturityDate();
    }
}
