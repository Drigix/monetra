package com.monetra.monetra.investment.infrastructure.persistence.repository;

import com.monetra.monetra.investment.infrastructure.persistence.entity.InvestmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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

    @Modifying
    @Query("DELETE FROM InvestmentEntity i WHERE i.userId = :userId AND i.id = :id")
    int deleteByUserIdAndId(@Param("userId") UUID userId, @Param("id") UUID id);
}
