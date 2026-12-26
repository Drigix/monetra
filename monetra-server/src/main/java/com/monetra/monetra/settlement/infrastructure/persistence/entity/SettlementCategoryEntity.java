package com.monetra.monetra.settlement.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;
import java.util.UUID;

/**
 * Persistence model of the {@link com.monetra.monetra.settlement.domain.model.SettlementCategory} aggregate.
 * The id is assigned by the domain (no generator); {@link #version} tells Spring Data whether the entity is new.
 */
@Entity
@Table(name = "settlement_category")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SettlementCategoryEntity {

    @Id
    @Column(name = "settlement_category_id", nullable = false, updatable = false)
    private UUID id;

    /** Null for a system category, shared by all users. */
    @Column(name = "user_data_id", updatable = false)
    private UUID userId;

    @Column(name = "name", length = 50, nullable = false)
    private String name;

    @Column(name = "description", length = 100)
    private String description;

    @Column(name = "icon", length = 50, nullable = false)
    private String icon;

    @Version
    @Column(name = "version", nullable = false)
    @Setter(AccessLevel.NONE)
    private Long version;

    public SettlementCategoryEntity(UUID id, UUID userId) {
        this.id = id;
        this.userId = userId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        return o instanceof SettlementCategoryEntity other && id != null && id.equals(other.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
