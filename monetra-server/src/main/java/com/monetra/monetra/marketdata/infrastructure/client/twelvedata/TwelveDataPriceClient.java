package com.monetra.monetra.marketdata.infrastructure.client.twelvedata;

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
 * Twelve Data {@code /quote} endpoint (primary provider). Stocks are asked by symbol and exchange
 * ({@code XTB} + {@code GPW}, {@code SAP} + {@code XETR}, {@code AAPL}), crypto by pair ({@code BTC/USD}).
 */
@Component
public class TwelveDataPriceClient implements PriceProviderClient {

    private final RestClient restClient;
    private final MarketDataProperties.Provider settings;
    private final Clock clock;

    public TwelveDataPriceClient(RestClient.Builder builder, MarketDataProperties properties, Clock clock) {
        this.settings = properties.twelveData();
        this.restClient = RestClients.create(builder, settings.baseUrl(), properties.timeout());
        this.clock = clock;
    }

    @Override
    public PriceOrigin origin() {
        return PriceOrigin.TWELVE_DATA;
    }

    @Override
    public Optional<String> symbolFor(QuoteRequest request) {
        if (!settings.hasApiKey()) {
            return Optional.empty();
        }
        return Optional.of(request.code().value());
    }

    @Override
    public Optional<MarketQuote> fetch(QuoteRequest request, String symbol) {
        Map<?, ?> body = restClient.get()
                .uri(uri -> {
                    uri.path("/quote").queryParam("symbol", symbol).queryParam("apikey", settings.apiKey());
                    exchangeOf(request.market()).ifPresent(exchange -> uri.queryParam("exchange", exchange));
                    return uri.build();
                })
                .retrieve()
                .body(Map.class);
        return parse(body, request).map(price -> new MarketQuote(price.amount(), price.currency(), clock.instant(),
                PriceOrigin.TWELVE_DATA));
    }

    static Optional<String> exchangeOf(InstrumentMarket market) {
        return switch (market) {
            case GPW -> Optional.of("GPW");
            case DE -> Optional.of("XETR");
            case US, CRYPTO -> Optional.empty();
        };
    }

    /**
     * Reads {@code close} (the latest price) and {@code currency}. Crypto quotes have no {@code currency} field,
     * so the quote currency is taken from the pair ({@code BTC/USD} gives USD).
     */
    static Optional<Price> parse(Map<?, ?> body, QuoteRequest request) {
        if (body == null || "error".equals(body.get("status"))) {
            return Optional.empty();
        }
        Optional<BigDecimal> price = Prices.positive(body.get("close"));
        Optional<Currency> currency = Prices.currency(body.get("currency"))
                .or(() -> quoteCurrencyOfPair(request));
        if (price.isEmpty() || currency.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(new Price(price.get(), currency.get()));
    }

    private static Optional<Currency> quoteCurrencyOfPair(QuoteRequest request) {
        String code = request.code().value();
        int slash = code.indexOf('/');
        return slash < 0 ? Optional.empty() : Prices.currency(code.substring(slash + 1));
    }

    record Price(BigDecimal amount, Currency currency) {
    }
}
