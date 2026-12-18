package com.monetra.monetra.settlement.infrastructure.persistence.repository;

import com.monetra.monetra.settlement.domain.model.SettlementOrigin;
import com.monetra.monetra.settlement.infrastructure.persistence.entity.SettlementEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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
}
