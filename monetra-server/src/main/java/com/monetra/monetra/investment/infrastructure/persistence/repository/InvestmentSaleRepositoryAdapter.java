package com.monetra.monetra.investment.infrastructure.persistence.repository;

import com.monetra.monetra.investment.application.port.out.InvestmentSaleRepository;
import com.monetra.monetra.investment.domain.model.InvestmentSale;
import com.monetra.monetra.investment.infrastructure.persistence.mapper.InvestmentSaleEntityMapper;
import com.monetra.monetra.shared.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Adapter of the {@link InvestmentSaleRepository} out port. Sales are insert-only.
 */
@Repository
@RequiredArgsConstructor
public class InvestmentSaleRepositoryAdapter implements InvestmentSaleRepository {

    private final SpringDataInvestmentSaleRepository sales;
    private final InvestmentSaleEntityMapper mapper;

    @Override
    public InvestmentSale save(InvestmentSale sale) {
        return mapper.toDomain(sales.save(mapper.toNewEntity(sale)));
    }

    @Override
    public List<InvestmentSale> findAllSoldBetween(UserId ownerId, LocalDate from, LocalDate to) {
        return sales.findAllByUserIdAndSaleDateBetweenOrderBySaleDateAsc(ownerId.value(), from, to)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }
}
