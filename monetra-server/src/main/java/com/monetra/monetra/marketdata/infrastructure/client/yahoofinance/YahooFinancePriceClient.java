package com.monetra.monetra.marketdata.infrastructure.client.yahoofinance;

import com.monetra.monetra.marketdata.application.port.out.MarketQuote;
import com.monetra.monetra.marketdata.application.port.out.QuoteRequest;
import com.monetra.monetra.marketdata.domain.model.PriceOrigin;
import com.monetra.monetra.marketdata.infrastructure.client.PriceProviderClient;
import com.monetra.monetra.marketdata.infrastructure.client.Prices;
import com.monetra.monetra.marketdata.infrastructure.client.RestClients;
import com.monetra.monetra.marketdata.infrastructure.config.MarketDataProperties;
import com.monetra.monetra.shared.domain.model.Currency;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Yahoo Finance chart endpoint ({@code /v8/finance/chart/{symbol}}), no API key. Covers every market, including GPW
 * and Xetra, which the free Twelve Data plan does not. Symbols use Yahoo suffixes: {@code XTB.WA} (GPW),
 * {@code SAP.DE} (Xetra), {@code BRK-B} (US) and {@code BTC-USD} (crypto).
 * <p>
 * Yahoo has no official API, so this endpoint may change; it is isolated in this one adapter.
 */
@Component
public class YahooFinancePriceClient implements PriceProviderClient {

    /** Yahoo rejects requests without a browser-like user agent. */
    private static final String USER_AGENT = "Mozilla/5.0 (compatible; monetra)";

    private final RestClient restClient;
    private final Clock clock;

    public YahooFinancePriceClient(RestClient.Builder builder, MarketDataProperties properties, Clock clock) {
        this.restClient = RestClients.create(builder, properties.yahooFinance().baseUrl(), properties.timeout());
        this.clock = clock;
    }

    @Override
    public PriceOrigin origin() {
        return PriceOrigin.YAHOO_FINANCE;
    }

    @Override
    public Optional<String> symbolFor(QuoteRequest request) {
        return Optional.of(symbol(request));
    }

    @Override
    public Optional<MarketQuote> fetch(QuoteRequest request, String symbol) {
        Map<?, ?> body = restClient.get()
                .uri(uri -> uri.path("/v8/finance/chart/{symbol}")
                        .queryParam("interval", "1d")
                        .queryParam("range", "1d")
                        .build(symbol))
                .header(HttpHeaders.USER_AGENT, USER_AGENT)
                .retrieve()
                .body(Map.class);
        return parse(body).map(price -> new MarketQuote(price.amount(), price.currency(), clock.instant(),
                PriceOrigin.YAHOO_FINANCE));
    }

    static String symbol(QuoteRequest request) {
        String code = request.code().value();
        return switch (request.market()) {
            case GPW -> code + ".WA";
            case DE -> code + ".DE";
            case US -> code.replace('.', '-');
            case CRYPTO -> code.replace('/', '-');
        };
    }

    /**
     * Reads {@code chart.result[0].meta.regularMarketPrice} and {@code meta.currency}.
     * An unknown symbol comes back with {@code chart.error} set and no result.
     */
    static Optional<Price> parse(Map<?, ?> body) {
        if (body == null || !(body.get("chart") instanceof Map<?, ?> chart) || chart.get("error") != null) {
            return Optional.empty();
        }
        if (!(chart.get("result") instanceof List<?> results) || results.isEmpty()
                || !(results.getFirst() instanceof Map<?, ?> result)
                || !(result.get("meta") instanceof Map<?, ?> meta)) {
            return Optional.empty();
        }
        Optional<BigDecimal> price = Prices.positive(meta.get("regularMarketPrice"));
        Optional<Currency> currency = Prices.currency(meta.get("currency"));
        if (price.isEmpty() || currency.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(new Price(price.get(), currency.get()));
    }

    record Price(BigDecimal amount, Currency currency) {
    }
}
