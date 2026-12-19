package com.monetra.monetra.marketdata.infrastructure.persistence.entity;

import com.monetra.monetra.marketdata.domain.model.IconContentType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;
import java.util.UUID;

/**
 * Icon file of an instrument (one row per instrument, removed with it by {@code ON DELETE CASCADE}).
 */
@Entity
@Table(name = "instrument_icon")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InstrumentIconEntity {

    @Id
    @Column(name = "instrument_id", nullable = false, updatable = false)
    private UUID instrumentId;

    @Enumerated(EnumType.STRING)
    @Column(name = "content_type", length = 10, nullable = false)
    private IconContentType contentType;

    @Column(name = "content", nullable = false)
    private byte[] content;

    public InstrumentIconEntity(UUID instrumentId) {
        this.instrumentId = instrumentId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        return o instanceof InstrumentIconEntity other && instrumentId != null
                && instrumentId.equals(other.getInstrumentId());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(instrumentId);
    }
}
