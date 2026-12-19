package com.monetra.monetra.marketdata.infrastructure.client;

import com.monetra.monetra.marketdata.application.port.out.MarketPriceProvider;
import com.monetra.monetra.marketdata.application.port.out.MarketQuote;
import com.monetra.monetra.marketdata.application.port.out.QuoteRequest;
import com.monetra.monetra.marketdata.domain.model.PriceOrigin;
import com.monetra.monetra.marketdata.infrastructure.config.MarketDataProperties;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Adapter of the {@link MarketPriceProvider} out port: asks the providers configured for the market
 * ({@code monetra.marketdata.chains}) one by one and returns the first usable price. A provider that fails,
 * has no API key or does not support the market is skipped. Successful quotes are cached for
 * {@code monetra.marketdata.cache-ttl}.
 */
@Component
public class FallbackMarketPriceProvider implements MarketPriceProvider {

    private static final Logger log = LoggerFactory.getLogger(FallbackMarketPriceProvider.class);

    private final Map<PriceOrigin, PriceProviderClient> clients;
    private final MarketDataProperties properties;
    private final Cache<QuoteRequest, MarketQuote> cache;

    public FallbackMarketPriceProvider(List<PriceProviderClient> clients, MarketDataProperties properties) {
        this.clients = clients.stream().collect(Collectors.toMap(PriceProviderClient::origin, Function.identity()));
        this.properties = properties;
        this.cache = Caffeine.newBuilder().expireAfterWrite(properties.cacheTtl()).maximumSize(1_000).build();
    }

    @Override
    public Optional<MarketQuote> fetchQuote(QuoteRequest request) {
        MarketQuote cached = cache.getIfPresent(request);
        if (cached != null) {
            return Optional.of(cached);
        }
        for (PriceOrigin origin : properties.chainFor(request.market())) {
            Optional<MarketQuote> quote = fetchFrom(clients.get(origin), request);
            if (quote.isPresent()) {
                cache.put(request, quote.get());
                return quote;
            }
        }
        log.warn("No provider returned a price for {}:{}", request.market(), request.code());
        return Optional.empty();
    }

    private static Optional<MarketQuote> fetchFrom(PriceProviderClient client, QuoteRequest request) {
        if (client == null) {
            return Optional.empty();
        }
        Optional<String> symbol = client.symbolFor(request);
        if (symbol.isEmpty()) {
            return Optional.empty();
        }
        try {
            Optional<MarketQuote> quote = client.fetch(request, symbol.get());
            if (quote.isEmpty()) {
                log.info("{} returned no price for {}", client.origin(), symbol.get());
            }
            return quote;
        } catch (RuntimeException ex) {
            log.warn("{} failed for {}: {}", client.origin(), symbol.get(), ex.getMessage());
            return Optional.empty();
        }
    }
}
