package com.monetra.monetra.marketdata.infrastructure.client.finnhub;

import com.monetra.monetra.marketdata.application.port.out.MarketQuote;
import com.monetra.monetra.marketdata.application.port.out.QuoteRequest;
import com.monetra.monetra.marketdata.domain.model.InstrumentMarket;
import com.monetra.monetra.marketdata.domain.model.PriceOrigin;
import com.monetra.monetra.marketdata.infrastructure.client.PriceProviderClient;
import com.monetra.monetra.marketdata.infrastructure.client.Prices;
import com.monetra.monetra.marketdata.infrastructure.client.RestClients;
import com.monetra.monetra.marketdata.infrastructure.config.MarketDataProperties;
import com.monetra.monetra.shared.domain.model.Currency;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.Map;
import java.util.Optional;

/**
 * Finnhub {@code /quote} endpoint (fallback for US stocks). The free plan covers mainly US stocks and the response
 * has no currency, so only {@link InstrumentMarket#US} instruments priced in USD are served.
 */
@Component
public class FinnhubPriceClient implements PriceProviderClient {

    private final RestClient restClient;
    private final MarketDataProperties.Provider settings;
    private final Clock clock;

    public FinnhubPriceClient(RestClient.Builder builder, MarketDataProperties properties, Clock clock) {
        this.settings = properties.finnhub();
        this.restClient = RestClients.create(builder, settings.baseUrl(), properties.timeout());
        this.clock = clock;
    }

    @Override
    public PriceOrigin origin() {
        return PriceOrigin.FINNHUB;
    }

    @Override
    public Optional<String> symbolFor(QuoteRequest request) {
        if (!settings.hasApiKey() || request.market() != InstrumentMarket.US || request.currency() != Currency.USD) {
            return Optional.empty();
        }
        return Optional.of(request.code().value());
    }

    @Override
    public Optional<MarketQuote> fetch(QuoteRequest request, String symbol) {
        Map<?, ?> body = restClient.get()
                .uri(uri -> uri.path("/quote").queryParam("symbol", symbol).queryParam("token", settings.apiKey()).build())
                .retrieve()
                .body(Map.class);
        return parse(body).map(price -> new MarketQuote(price, Currency.USD, clock.instant(), PriceOrigin.FINNHUB));
    }

    /**
     * Reads {@code c} (current price). Finnhub answers an unknown symbol with {@code c = 0}.
     */
    static Optional<BigDecimal> parse(Map<?, ?> body) {
        return body == null ? Optional.empty() : Prices.positive(body.get("c"));
    }
}
