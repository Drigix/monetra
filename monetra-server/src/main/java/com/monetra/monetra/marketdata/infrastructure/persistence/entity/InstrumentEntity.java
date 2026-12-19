package com.monetra.monetra.marketdata.infrastructure.persistence.entity;

import com.monetra.monetra.marketdata.domain.model.IconContentType;
import com.monetra.monetra.marketdata.domain.model.InstrumentMarket;
import com.monetra.monetra.marketdata.domain.model.PriceOrigin;
import com.monetra.monetra.shared.domain.model.Currency;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Persistence model of the {@link com.monetra.monetra.marketdata.domain.model.Instrument} aggregate.
 * The icon file lives in {@link InstrumentIconEntity}; only its type and upload time are kept here.
 * The id is assigned by the domain (no generator); {@link #version} tells Spring Data whether the entity is new.
 */
@Entity
@Table(name = "instrument")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InstrumentEntity {

    @Id
    @Column(name = "instrument_id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "user_data_id", nullable = false, updatable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "market", length = 10, nullable = false)
    private InstrumentMarket market;

    @Column(name = "code", length = 20, nullable = false, updatable = false)
    private String code;

    @Column(name = "name", length = 100, nullable = false)
    private String name;

    @Column(name = "price", precision = 25, scale = 8, nullable = false)
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    @Column(name = "currency", length = 3, nullable = false)
    private Currency currency;

    @Column(name = "quoted_at", nullable = false)
    private Instant quotedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "price_origin", length = 20, nullable = false)
    private PriceOrigin priceOrigin;

    @Enumerated(EnumType.STRING)
    @Column(name = "icon_content_type", length = 10)
    private IconContentType iconContentType;

    @Column(name = "icon_uploaded_at")
    private Instant iconUploadedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    @Column(name = "version", nullable = false)
    @Setter(AccessLevel.NONE)
    private Long version;

    public InstrumentEntity(UUID id, UUID userId, String code) {
        this.id = id;
        this.userId = userId;
        this.code = code;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        return o instanceof InstrumentEntity other && id != null && id.equals(other.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
