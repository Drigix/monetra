package com.monetra.monetra.investment.infrastructure.client;

import com.monetra.monetra.investment.application.port.out.LinkPriceFetcher;
import com.monetra.monetra.investment.domain.model.PriceRefreshUrl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

/**
 * Adapter of the {@link LinkPriceFetcher} out port, ported from the old {@code RefreshPriceService}:
 * calls the link and reads the price from {@code sizeprices.value} of the JSON response.
 */
@Component
public class RestLinkPriceFetcher implements LinkPriceFetcher {

    private static final Logger log = LoggerFactory.getLogger(RestLinkPriceFetcher.class);

    private final RestClient restClient = RestClient.create();

    @Override
    public Optional<BigDecimal> fetchUnitPrice(PriceRefreshUrl url) {
        try {
            Map<?, ?> body = restClient.get().uri(url.asUri()).retrieve().body(Map.class);
            return readPrice(body);
        } catch (RestClientException | IllegalArgumentException ex) {
            log.warn("Could not read price from {}: {}", url, ex.getMessage());
            return Optional.empty();
        }
    }

    static Optional<BigDecimal> readPrice(Map<?, ?> body) {
        if (body == null || !(body.get("sizeprices") instanceof Map<?, ?> sizePrices)) {
            return Optional.empty();
        }
        Object value = sizePrices.get("value");
        if (value instanceof Number || value instanceof String) {
            try {
                return Optional.of(new BigDecimal(value.toString().trim().replace(',', '.')));
            } catch (NumberFormatException ex) {
                return Optional.empty();
            }
        }
        return Optional.empty();
    }
}
