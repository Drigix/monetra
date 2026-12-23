package com.monetra.monetra.investment.application.port.out;

import com.monetra.monetra.investment.application.query.MonthlySaleTotals;
import com.monetra.monetra.investment.domain.model.InvestmentSale;
import com.monetra.monetra.investment.domain.model.InvestmentType;
import com.monetra.monetra.shared.domain.model.Currency;
import com.monetra.monetra.shared.domain.model.UserId;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

/**
 * Persistence of {@link InvestmentSale}. Every lookup is scoped to the owner.
 */
public interface InvestmentSaleRepository {

    InvestmentSale save(InvestmentSale sale);

    /**
     * Sales with a sale date between {@code from} and {@code to} (both included), ordered by sale date.
     */
    List<InvestmentSale> findAllSoldBetween(UserId ownerId, LocalDate from, LocalDate to);

    /**
     * Sums per month of the sales of the given types in the given currency with a sale date between
     * {@code from} and {@code to} (both included). Months without sales are not returned.
     */
    List<MonthlySaleTotals> summarizeByMonths(UserId ownerId, LocalDate from, LocalDate to,
                                              Collection<InvestmentType> types, Currency currency);
}
