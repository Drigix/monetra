package com.monetra.monetra.marketdata.application.query;

import com.monetra.monetra.marketdata.domain.model.Instrument;
import com.monetra.monetra.marketdata.domain.model.InstrumentIcon;
import com.monetra.monetra.marketdata.domain.model.InstrumentMarket;
import com.monetra.monetra.marketdata.domain.model.InstrumentType;
import com.monetra.monetra.marketdata.domain.model.PriceOrigin;
import com.monetra.monetra.shared.domain.model.Currency;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Read model of one instrument, returned by the use cases.
 *
 * @param iconUploadedAt {@code null} when the instrument has no icon
 */
public record InstrumentView(UUID id,
                             InstrumentMarket market,
                             InstrumentType type,
                             String code,
                             String name,
                             BigDecimal price,
                             Currency currency,
                             Instant quotedAt,
                             PriceOrigin priceOrigin,
                             Instant iconUploadedAt,
                             Instant createdAt,
                             Instant updatedAt) {

    public static InstrumentView from(Instrument instrument) {
        return new InstrumentView(
                instrument.id().value(),
                instrument.market(),
                instrument.type(),
                instrument.code().value(),
                instrument.name().value(),
                instrument.quote().price().amount(),
                instrument.currency(),
                instrument.quote().quotedAt(),
                instrument.quote().origin(),
                instrument.icon().map(InstrumentIcon::uploadedAt).orElse(null),
                instrument.createdAt(),
                instrument.updatedAt());
    }

    public boolean hasIcon() {
        return iconUploadedAt != null;
    }
}
