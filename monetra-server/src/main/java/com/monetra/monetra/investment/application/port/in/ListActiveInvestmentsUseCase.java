package com.monetra.monetra.investment.application.port.in;

import com.monetra.monetra.investment.application.query.InvestmentView;
import com.monetra.monetra.shared.domain.model.UserId;

import java.time.LocalDate;
import java.util.List;

public interface ListActiveInvestmentsUseCase {

    /**
     * Investments of the user active on {@code date} (fixed-term ones not matured before it), valued on that day.
     * Replaces the old {@code findAllToDate}.
     */
    List<InvestmentView> listActive(UserId ownerId, LocalDate date);
}
