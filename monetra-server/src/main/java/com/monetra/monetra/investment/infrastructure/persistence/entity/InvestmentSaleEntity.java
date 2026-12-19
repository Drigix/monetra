package com.monetra.monetra.investment.infrastructure.persistence.entity;

import com.monetra.monetra.investment.domain.model.InvestmentType;
import com.monetra.monetra.shared.domain.model.Currency;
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

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * Persistence model of {@link com.monetra.monetra.investment.domain.model.InvestmentSale}.
 * A sale never changes, so every column is insert-only and there is no version.
 * The id is assigned by the domain (no generator).
 */
@Entity
@Table(name = "investment_sale")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InvestmentSaleEntity {

    @Id
    @Column(name = "investment_sale_id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "user_data_id", nullable = false, updatable = false)
    private UUID userId;

    /** Reference only, without a foreign key: the investment row is deleted after the sale. */
    @Column(name = "investment_id", nullable = false, updatable = false)
    private UUID investmentId;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", length = 10, nullable = false, updatable = false)
    private InvestmentType type;

    @Column(name = "description", length = 100, nullable = false, updatable = false)
    private String description;

    @Column(name = "link_url", length = 300, updatable = false)
    private String linkUrl;

    @Column(name = "purchase_date", nullable = false, updatable = false)
    private LocalDate purchaseDate;

    @Column(name = "sale_date", nullable = false, updatable = false)
    private LocalDate saleDate;

    @Column(name = "purchase_value", precision = 19, scale = 2, nullable = false, updatable = false)
    private BigDecimal purchaseValue;

    @Column(name = "sale_value", precision = 19, scale = 2, nullable = false, updatable = false)
    private BigDecimal saleValue;

    @Enumerated(EnumType.STRING)
    @Column(name = "currency", length = 3, nullable = false, updatable = false)
    private Currency currency;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public InvestmentSaleEntity(UUID id, UUID userId) {
        this.id = id;
        this.userId = userId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        return o instanceof InvestmentSaleEntity other && id != null && id.equals(other.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
