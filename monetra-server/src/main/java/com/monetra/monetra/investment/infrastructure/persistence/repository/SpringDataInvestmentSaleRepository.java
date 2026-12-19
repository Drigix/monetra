package com.monetra.monetra.investment.infrastructure.persistence.repository;

import com.monetra.monetra.investment.infrastructure.persistence.entity.InvestmentSaleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Spring Data access to {@link InvestmentSaleEntity}. Used only by {@link InvestmentSaleRepositoryAdapter}.
 * Every query is scoped to the owner ({@code userId}).
 */
public interface SpringDataInvestmentSaleRepository extends JpaRepository<InvestmentSaleEntity, UUID> {

    List<InvestmentSaleEntity> findAllByUserIdAndSaleDateBetweenOrderBySaleDateAsc(UUID userId, LocalDate from, LocalDate to);
}
