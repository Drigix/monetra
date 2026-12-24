package com.monetra.monetra.investment.infrastructure.persistence.entity;

import com.monetra.monetra.investment.domain.model.CapitalizationPeriod;
import com.monetra.monetra.investment.domain.model.InvestmentType;
import com.monetra.monetra.investment.domain.model.PriceSourceKind;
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
 * Persistence model of the {@link com.monetra.monetra.investment.domain.model.Investment} aggregate.
 * One table for every investment type: columns of other valuation kinds stay {@code null}
 * (see the CHECK constraints in {@code changelog-2026-12-18.yaml}).
 * The id is assigned by the domain (no generator); {@link #version} tells Spring Data whether the entity is new.
 */
@Entity
@Table(name = "investment")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InvestmentEntity {

    @Id
    @Column(name = "investment_id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "user_data_id", nullable = false, updatable = false)
    private UUID userId;

    /** Never changes after creation. */
    @Enumerated(EnumType.STRING)
    @Column(name = "type", length = 10, nullable = false, updatable = false)
    private InvestmentType type;

    @Column(name = "description", length = 100, nullable = false)
    private String description;

    @Column(name = "link_url", length = 300)
    private String linkUrl;

    @Column(name = "purchase_date", nullable = false)
    private LocalDate purchaseDate;

    /** Never changes after creation. */
    @Enumerated(EnumType.STRING)
    @Column(name = "currency", length = 3, nullable = false, updatable = false)
    private Currency currency;

    /** Market purchase value, interest principal or nominal cash amount. */
    @Column(name = "purchase_value", precision = 19, scale = 2, nullable = false)
    private BigDecimal purchaseValue;

    // Market valuation (STOCK, CRYPTO, GOLD, SILVER)

    @Column(name = "average_purchase_price", precision = 25, scale = 8)
    private BigDecimal averagePurchasePrice;

    /** Currency of the average purchase price and of the last unit price; may differ from {@link #currency}. */
    @Enumerated(EnumType.STRING)
    @Column(name = "price_currency", length = 3)
    private Currency priceCurrency;

    @Enumerated(EnumType.STRING)
    @Column(name = "price_source", length = 10)
    private PriceSourceKind priceSource;

    @Column(name = "instrument_code", length = 20)
    private String instrumentCode;

    @Column(name = "price_refresh_url", length = 300)
    private String priceRefreshUrl;

    @Column(name = "last_unit_price", precision = 25, scale = 8)
    private BigDecimal lastUnitPrice;

    @Column(name = "last_quoted_at")
    private Instant lastQuotedAt;

    // Interest valuation (BONDS, DEPOSIT)

    @Column(name = "annual_rate", precision = 7, scale = 4)
    private BigDecimal annualRate;

    @Enumerated(EnumType.STRING)
    @Column(name = "capitalization", length = 20)
    private CapitalizationPeriod capitalization;

    @Column(name = "maturity_date")
    private LocalDate maturityDate;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    @Column(name = "version", nullable = false)
    @Setter(AccessLevel.NONE)
    private Long version;

    public InvestmentEntity(UUID id, UUID userId) {
        this.id = id;
        this.userId = userId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        return o instanceof InvestmentEntity other && id != null && id.equals(other.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
