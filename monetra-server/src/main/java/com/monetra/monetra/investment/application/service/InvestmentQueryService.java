package com.monetra.monetra.investment.application.service;

import com.monetra.monetra.investment.application.port.in.GetInvestmentUseCase;
import com.monetra.monetra.investment.application.port.in.ListActiveInvestmentsUseCase;
import com.monetra.monetra.investment.application.port.in.ListInvestmentSalesUseCase;
import com.monetra.monetra.investment.application.port.out.InvestmentRepository;
import com.monetra.monetra.investment.application.port.out.InvestmentSaleRepository;
import com.monetra.monetra.investment.application.query.InvestmentSaleView;
import com.monetra.monetra.investment.application.query.InvestmentView;
import com.monetra.monetra.investment.domain.exception.InvestmentNotFoundException;
import com.monetra.monetra.investment.domain.model.InvestmentId;
import com.monetra.monetra.shared.domain.exception.InvalidDateRangeException;
import com.monetra.monetra.shared.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/**
 * Read side of the investment module: investments and sold investments. Chart queries will be added here.
 */
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class InvestmentQueryService implements GetInvestmentUseCase,
        ListActiveInvestmentsUseCase,
        ListInvestmentSalesUseCase {

    private final InvestmentRepository investmentRepository;
    private final InvestmentSaleRepository saleRepository;
    private final Clock clock;

    @Override
    public InvestmentView get(UserId ownerId, InvestmentId investmentId) {
        return investmentRepository.findById(ownerId, investmentId)
                .map(investment -> InvestmentView.from(investment, LocalDate.now(clock)))
                .orElseThrow(() -> new InvestmentNotFoundException(investmentId));
    }

    @Override
    public List<InvestmentView> listActive(UserId ownerId, LocalDate date) {
        return investmentRepository.findAllActiveAt(ownerId, date).stream()
                .map(investment -> InvestmentView.from(investment, date))
                .toList();
    }

    @Override
    public List<InvestmentSaleView> listSales(UserId ownerId, LocalDate from, LocalDate to) {
        if (from.isAfter(to)) {
            throw new InvalidDateRangeException(from, to);
        }
        return saleRepository.findAllSoldBetween(ownerId, from, to).stream()
                .map(InvestmentSaleView::from)
                .toList();
    }
}
