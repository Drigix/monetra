package com.monetra.monetra.investment.application.port.in;

import com.monetra.monetra.investment.application.query.InvestmentSaleView;
import com.monetra.monetra.shared.domain.model.UserId;

import java.time.LocalDate;
import java.util.List;

public interface ListInvestmentSalesUseCase {

    /**
     * Sales of the user with a sale date between {@code from} and {@code to} (both included), ordered by sale date.
     */
    List<InvestmentSaleView> listSales(UserId ownerId, LocalDate from, LocalDate to);
}
