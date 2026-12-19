package com.monetra.monetra.marketdata.infrastructure.persistence.repository;

import com.monetra.monetra.marketdata.infrastructure.persistence.entity.InstrumentIconEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Spring Data access to {@link InstrumentIconEntity}. Used only by {@link InstrumentIconRepositoryAdapter}.
 */
public interface SpringDataInstrumentIconRepository extends JpaRepository<InstrumentIconEntity, UUID> {
}
