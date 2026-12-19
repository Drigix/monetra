package com.monetra.monetra.marketdata.infrastructure.config;

import com.monetra.monetra.marketdata.domain.model.InstrumentMarket;
import com.monetra.monetra.marketdata.domain.model.PriceOrigin;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Market data settings from {@code monetra.marketdata}.
 *
 * @param cacheTtl how long a fetched price is reused, so a double click does not use up the provider limits
 * @param timeout  connect and read timeout of each provider call
 * @param chains   providers asked for each market, in order; a market without an entry is not refreshed
 */
@ConfigurationProperties("monetra.marketdata")
public record MarketDataProperties(@DefaultValue("60s") Duration cacheTtl,
                                   @DefaultValue("10s") Duration timeout,
                                   @DefaultValue Provider twelveData,
                                   @DefaultValue Provider finnhub,
                                   @DefaultValue Provider stooq,
                                   Map<InstrumentMarket, List<PriceOrigin>> chains) {

    public MarketDataProperties {
        chains = chains == null ? Map.of() : Map.copyOf(chains);
    }

    public List<PriceOrigin> chainFor(InstrumentMarket market) {
        return chains.getOrDefault(market, List.of());
    }

    /**
     * @param apiKey optional; a provider that needs a key is skipped when it is blank
     */
    public record Provider(String baseUrl, String apiKey) {

        public boolean hasApiKey() {
            return apiKey != null && !apiKey.isBlank();
        }
    }
}
