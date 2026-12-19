package com.monetra.monetra.marketdata.infrastructure.persistence.repository;

import com.monetra.monetra.marketdata.domain.model.InstrumentMarket;
import com.monetra.monetra.marketdata.infrastructure.persistence.entity.InstrumentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data access to {@link InstrumentEntity}. Used only by {@link InstrumentRepositoryAdapter}.
 * Every query is scoped to the owner ({@code userId}).
 */
public interface SpringDataInstrumentRepository extends JpaRepository<InstrumentEntity, UUID> {

    Optional<InstrumentEntity> findByIdAndUserId(UUID id, UUID userId);

    List<InstrumentEntity> findAllByUserIdAndIdIn(UUID userId, Collection<UUID> ids);

    List<InstrumentEntity> findAllByUserIdOrderByNameAsc(UUID userId);

    List<InstrumentEntity> findAllByUserIdAndMarketInOrderByNameAsc(UUID userId, Collection<InstrumentMarket> markets);

    boolean existsByUserIdAndCode(UUID userId, String code);

    @Modifying
    @Query("DELETE FROM InstrumentEntity i WHERE i.userId = :userId AND i.id = :id")
    int deleteByUserIdAndId(@Param("userId") UUID userId, @Param("id") UUID id);
}
