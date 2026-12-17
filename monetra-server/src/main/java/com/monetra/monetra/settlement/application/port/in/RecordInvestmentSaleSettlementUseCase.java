package com.monetra.monetra.settlement.application.port.in;

import com.monetra.monetra.settlement.application.query.SettlementView;

import java.util.Optional;

/**
 * Internal use case (no REST endpoint) used when an investment is sold.
 */
public interface RecordInvestmentSaleSettlementUseCase {

    /**
     * @return the created entry, or empty when the sale had no profit or loss
     * or was already recorded
     */
    Optional<SettlementView> recordInvestmentSale(RecordInvestmentSaleSettlementCommand command);
}
