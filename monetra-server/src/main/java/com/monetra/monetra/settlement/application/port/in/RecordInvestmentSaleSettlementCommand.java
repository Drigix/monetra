package com.monetra.monetra.settlement.application.port.in;

import com.monetra.monetra.settlement.domain.model.ExternalLink;
import com.monetra.monetra.settlement.domain.model.SettlementDescription;
import com.monetra.monetra.shared.domain.model.Money;
import com.monetra.monetra.shared.domain.model.UserId;

import java.time.YearMonth;
import java.util.Objects;
import java.util.UUID;

/**
 * Realized result of a sold investment, sent by the investment module.
 *
 * @param saleId identifies the sale; the same sale is recorded at most once
 * @param link   optional, may be {@code null}
 */
public record RecordInvestmentSaleSettlementCommand(UserId ownerId,
                                                    UUID saleId,
                                                    YearMonth soldIn,
                                                    SettlementDescription description,
                                                    ExternalLink link,
                                                    Money purchaseValue,
                                                    Money saleValue) {

    public RecordInvestmentSaleSettlementCommand {
        Objects.requireNonNull(ownerId, "ownerId");
        Objects.requireNonNull(saleId, "saleId");
        Objects.requireNonNull(soldIn, "soldIn");
        Objects.requireNonNull(description, "description");
        Objects.requireNonNull(purchaseValue, "purchaseValue");
        Objects.requireNonNull(saleValue, "saleValue");
    }
}
