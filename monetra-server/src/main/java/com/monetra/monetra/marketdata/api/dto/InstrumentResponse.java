package com.monetra.monetra.marketdata.api.dto;

import com.monetra.monetra.marketdata.domain.model.InstrumentMarket;
import com.monetra.monetra.marketdata.domain.model.InstrumentType;
import com.monetra.monetra.marketdata.domain.model.PriceOrigin;
import com.monetra.monetra.shared.domain.model.Currency;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * @param iconUrl {@code null} when the instrument has no icon; the version parameter changes with every upload
 */
public record InstrumentResponse(UUID id,
                                 InstrumentMarket market,
                                 InstrumentType type,
                                 String code,
                                 String name,
                                 BigDecimal price,
                                 Currency currency,
                                 Instant quotedAt,
                                 PriceOrigin priceOrigin,
                                 String iconUrl,
                                 Instant createdAt,
                                 Instant updatedAt) {
}
