package com.monetra.monetra.investment.application.port.out;

import com.monetra.monetra.investment.domain.model.PriceRefreshUrl;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Reads the current unit price from a price link (the old {@code RefreshPriceService},
 * which read {@code sizeprices.value} from the response).
 */
public interface LinkPriceFetcher {

    /**
     * @return the price in the investment currency, or empty when the link failed or returned no price
     */
    Optional<BigDecimal> fetchUnitPrice(PriceRefreshUrl url);
}
