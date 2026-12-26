package com.monetra.monetra.settlement.infrastructure.persistence.entity;

import com.monetra.monetra.settlement.domain.model.SettlementOrigin;
import com.monetra.monetra.settlement.domain.model.SettlementType;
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
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * Persistence model of the {@link com.monetra.monetra.settlement.domain.model.Settlement} aggregate.
 * The id is assigned by the domain (no generator); {@link #version} tells Spring Data whether the entity is new.
 */
@Entity
@Table(name = "settlement")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SettlementEntity {

    @Id
    @Column(name = "settlement_id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "user_data_id", nullable = false, updatable = false)
    private UUID userId;

    /** Null for a single-month entry; changes when an entry joins or leaves a series. */
    @Column(name = "series_id")
    private UUID seriesId;

    /** Null when no category was chosen. */
    @Column(name = "settlement_category_id")
    private UUID categoryId;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", length = 3, nullable = false)
    private SettlementType type;

    /** First day of the settlement month (YearMonth in the domain). */
    @Column(name = "period", nullable = false)
    private LocalDate period;

    @Column(name = "description", length = 100, nullable = false)
    private String description;

    @Column(name = "link_url", length = 300)
    private String linkUrl;

    @Column(name = "amount", precision = 19, scale = 2, nullable = false)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "currency", length = 3, nullable = false)
    private Currency currency;

    @Enumerated(EnumType.STRING)
    @Column(name = "origin", length = 20, nullable = false, updatable = false)
    private SettlementOrigin origin;

    /** Set only for entries not created manually, e.g. the investment sale id. */
    @Column(name = "origin_ref", updatable = false)
    private UUID originRef;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    @Column(name = "version", nullable = false)
    @Setter(AccessLevel.NONE)
    private Long version;

    public SettlementEntity(UUID id, UUID userId) {
        this.id = id;
        this.userId = userId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        return o instanceof SettlementEntity other && id != null && id.equals(other.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
