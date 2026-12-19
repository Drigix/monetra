package com.monetra.monetra.settlement.application.service;

import com.monetra.monetra.investment.domain.event.InvestmentSold;
import com.monetra.monetra.settlement.application.port.in.RecordInvestmentSaleSettlementCommand;
import com.monetra.monetra.settlement.application.port.in.RecordInvestmentSaleSettlementUseCase;
import com.monetra.monetra.settlement.domain.model.SettlementDescription;
import com.monetra.monetra.shared.domain.model.ExternalLink;
import lombok.RequiredArgsConstructor;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

import java.time.YearMonth;

/**
 * Records the realized result of a sold investment as an income (profit) or an expense (loss),
 * as the old {@code saveFromSavingSettlement} did. Runs after the sale is committed, in its own transaction;
 * the event publication registry retries it if it fails. A sale is recorded at most once (by its id).
 */
@Component
@RequiredArgsConstructor
public class InvestmentSoldListener {

    private final RecordInvestmentSaleSettlementUseCase recordInvestmentSaleSettlementUseCase;

    @ApplicationModuleListener
    public void on(InvestmentSold event) {
        recordInvestmentSaleSettlementUseCase.recordInvestmentSale(new RecordInvestmentSaleSettlementCommand(
                event.ownerId(),
                event.saleId(),
                YearMonth.from(event.saleDate()),
                new SettlementDescription(event.description()),
                ExternalLink.ofNullable(event.link()),
                event.purchaseValue(),
                event.saleValue()));
    }
}
