package com.monetra.monetra.investment.domain.model;

import com.monetra.monetra.shared.domain.model.Currency;
import com.monetra.monetra.shared.domain.model.Money;

/**
 * Valuation data of an investment. Its kind must match {@link InvestmentType#valuationKind()}
 * and never changes after the investment is created.
 */
public sealed interface Valuation permits MarketValuation, InterestValuation, NominalValuation {

    ValuationKind kind();

    /**
     * What the user paid (market), deposited (interest) or put aside (nominal).
     */
    Money purchaseValue();

    default Currency currency() {
        return purchaseValue().currency();
    }
}
