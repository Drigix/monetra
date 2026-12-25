package com.monetra.monetra.settlement.infrastructure.persistence.repository;

import com.monetra.monetra.settlement.infrastructure.persistence.entity.SettlementCategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

/**
 * Spring Data access to {@link SettlementCategoryEntity}. Used only by {@link SettlementCategoryRepositoryAdapter}.
 */
public interface SpringDataSettlementCategoryRepository extends JpaRepository<SettlementCategoryEntity, UUID> {

    /** System categories and the ones of the user. */
    List<SettlementCategoryEntity> findAllByUserIdIsNullOrUserId(UUID userId);

    @Modifying
    @Query("DELETE FROM SettlementCategoryEntity c WHERE c.userId = :userId AND c.id = :id")
    int deleteByUserIdAndId(@Param("userId") UUID userId, @Param("id") UUID id);
}
