package com.monetra.monetra.investment.infrastructure.persistence.repository;

import com.monetra.monetra.investment.application.port.out.InvestmentSaleRepository;
import com.monetra.monetra.investment.application.query.MonthlySaleTotals;
import com.monetra.monetra.investment.domain.model.InvestmentSale;
import com.monetra.monetra.investment.domain.model.InvestmentType;
import com.monetra.monetra.investment.infrastructure.persistence.mapper.InvestmentSaleEntityMapper;
import com.monetra.monetra.shared.domain.model.Currency;
import com.monetra.monetra.shared.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

/**
 * Adapter of the {@link InvestmentSaleRepository} out port. Sales are insert-only.
 */
@Repository
@RequiredArgsConstructor
public class InvestmentSaleRepositoryAdapter implements InvestmentSaleRepository {

    private final SpringDataInvestmentSaleRepository springDataInvestmentSaleRepository;
    private final InvestmentSaleEntityMapper mapper;

    @Override
    public InvestmentSale save(InvestmentSale sale) {
        return mapper.toDomain(springDataInvestmentSaleRepository.save(mapper.toNewEntity(sale)));
    }

    @Override
    public List<InvestmentSale> findAllSoldBetween(UserId ownerId, LocalDate from, LocalDate to) {
        return springDataInvestmentSaleRepository.findAllByUserIdAndSaleDateBetweenOrderBySaleDateAsc(ownerId.value(), from, to)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<MonthlySaleTotals> summarizeByMonths(UserId ownerId, LocalDate from, LocalDate to,
                                                     Collection<InvestmentType> types, Currency currency) {
        if (types.isEmpty()) {
            return List.of();
        }
        return springDataInvestmentSaleRepository.summarizeByMonths(ownerId.value(), from, to, types, currency).stream()
                .map(row -> new MonthlySaleTotals(row.getSaleMonth(), row.getCount(), row.getPurchaseValue(), row.getSaleValue()))
                .toList();
    }
}
