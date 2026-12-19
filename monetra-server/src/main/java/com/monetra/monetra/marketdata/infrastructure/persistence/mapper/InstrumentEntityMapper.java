package com.monetra.monetra.marketdata.infrastructure.persistence.mapper;

import com.monetra.monetra.marketdata.domain.model.Instrument;
import com.monetra.monetra.marketdata.domain.model.InstrumentIcon;
import com.monetra.monetra.marketdata.domain.model.InstrumentId;
import com.monetra.monetra.marketdata.domain.model.InstrumentName;
import com.monetra.monetra.marketdata.domain.model.InstrumentPrice;
import com.monetra.monetra.marketdata.domain.model.InstrumentQuote;
import com.monetra.monetra.marketdata.infrastructure.persistence.entity.InstrumentEntity;
import com.monetra.monetra.shared.domain.model.InstrumentCode;
import com.monetra.monetra.shared.domain.model.UserId;
import org.springframework.stereotype.Component;

/**
 * Maps between the {@link Instrument} aggregate and {@link InstrumentEntity}.
 * Written by hand because the aggregate is built through factory methods and value objects.
 */
@Component
public class InstrumentEntityMapper {

    public Instrument toDomain(InstrumentEntity entity) {
        InstrumentIcon icon = entity.getIconContentType() == null
                ? null
                : new InstrumentIcon(entity.getIconContentType(), entity.getIconUploadedAt());
        return Instrument.restore(
                new InstrumentId(entity.getId()),
                new UserId(entity.getUserId()),
                entity.getMarket(),
                new InstrumentCode(entity.getCode()),
                new InstrumentName(entity.getName()),
                icon,
                new InstrumentQuote(InstrumentPrice.of(entity.getPrice(), entity.getCurrency()),
                        entity.getQuotedAt(), entity.getPriceOrigin()),
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }

    /**
     * Creates a new entity for an aggregate that is not stored yet.
     */
    public InstrumentEntity toNewEntity(Instrument instrument) {
        InstrumentEntity entity = new InstrumentEntity(instrument.id().value(), instrument.ownerId().value(),
                instrument.code().value());
        entity.setCreatedAt(instrument.createdAt());
        copyToEntity(instrument, entity);
        return entity;
    }

    /**
     * Copies the changeable aggregate state onto a new or managed entity.
     * Id, owner, code, creation time and version are not touched.
     */
    public void copyToEntity(Instrument instrument, InstrumentEntity entity) {
        entity.setMarket(instrument.market());
        entity.setName(instrument.name().value());
        entity.setPrice(instrument.quote().price().amount());
        entity.setCurrency(instrument.currency());
        entity.setQuotedAt(instrument.quote().quotedAt());
        entity.setPriceOrigin(instrument.quote().origin());
        entity.setIconContentType(instrument.icon().map(InstrumentIcon::contentType).orElse(null));
        entity.setIconUploadedAt(instrument.icon().map(InstrumentIcon::uploadedAt).orElse(null));
        entity.setUpdatedAt(instrument.updatedAt());
    }
}
