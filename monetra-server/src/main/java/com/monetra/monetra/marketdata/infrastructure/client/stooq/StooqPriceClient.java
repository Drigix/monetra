package com.monetra.monetra.marketdata.infrastructure.client.stooq;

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
import java.util.Locale;
import java.util.Optional;

/**
 * Stooq quote CSV (no API key), used mainly for GPW. Symbols are lower case: GPW without a suffix ({@code xtb}),
 * German stocks with {@code .de} ({@code sap.de}) and US stocks with {@code .us} ({@code aapl.us}).
 * Stooq returns no currency, so the market currency is assumed (PLN, EUR, USD).
 */
@Component
public class StooqPriceClient implements PriceProviderClient {

    private final RestClient restClient;
    private final Clock clock;

    public StooqPriceClient(RestClient.Builder builder, MarketDataProperties properties, Clock clock) {
        this.restClient = RestClients.create(builder, properties.stooq().baseUrl(), properties.timeout());
        this.clock = clock;
    }

    @Override
    public PriceOrigin origin() {
        return PriceOrigin.STOOQ;
    }

    @Override
    public Optional<String> symbolFor(QuoteRequest request) {
        return currencyOf(request.market())
                .filter(currency -> currency == request.currency())
                .map(currency -> symbol(request));
    }

    @Override
    public Optional<MarketQuote> fetch(QuoteRequest request, String symbol) {
        String csv = restClient.get()
                .uri(uri -> uri.path("/q/l/")
                        .queryParam("s", symbol)
                        .queryParam("f", "sd2t2c")
                        .queryParam("h")
                        .queryParam("e", "csv")
                        .build())
                .retrieve()
                .body(String.class);
        return parse(csv).map(price -> new MarketQuote(price, request.currency(), clock.instant(), PriceOrigin.STOOQ));
    }

    static Optional<Currency> currencyOf(InstrumentMarket market) {
        return switch (market) {
            case GPW -> Optional.of(Currency.PLN);
            case DE -> Optional.of(Currency.EUR);
            case US -> Optional.of(Currency.USD);
            case CRYPTO -> Optional.empty();
        };
    }

    static String symbol(QuoteRequest request) {
        String code = request.code().value().toLowerCase(Locale.ROOT);
        return switch (request.market()) {
            case GPW -> code;
            case DE -> code + ".de";
            case US -> code + ".us";
            case CRYPTO -> throw new IllegalArgumentException("Stooq does not serve crypto instruments");
        };
    }

    /**
     * Reads the {@code Close} column of a response such as
     * {@code Symbol,Date,Time,Close\nXTB,2026-12-18,17:04:54,66.5}. An unknown symbol has {@code N/D}.
     */
    static Optional<BigDecimal> parse(String csv) {
        if (csv == null || csv.isBlank()) {
            return Optional.empty();
        }
        String[] lines = csv.strip().split("\\R");
        if (lines.length < 2) {
            return Optional.empty();
        }
        String[] header = lines[0].split(",");
        String[] values = lines[1].split(",");
        for (int i = 0; i < header.length && i < values.length; i++) {
            if ("close".equalsIgnoreCase(header[i].trim())) {
                return Prices.positive(values[i].trim());
            }
        }
        return Optional.empty();
    }
}
