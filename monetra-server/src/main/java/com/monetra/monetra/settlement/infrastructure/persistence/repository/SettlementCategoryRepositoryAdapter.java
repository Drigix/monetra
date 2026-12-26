package com.monetra.monetra.settlement.infrastructure.persistence.repository;

import com.monetra.monetra.settlement.application.port.out.SettlementCategoryRepository;
import com.monetra.monetra.settlement.domain.model.SettlementCategory;
import com.monetra.monetra.settlement.domain.model.SettlementCategoryId;
import com.monetra.monetra.settlement.infrastructure.persistence.entity.SettlementCategoryEntity;
import com.monetra.monetra.settlement.infrastructure.persistence.mapper.SettlementCategoryEntityMapper;
import com.monetra.monetra.shared.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Adapter of the {@link SettlementCategoryRepository} out port. Translates between the domain aggregate
 * and the JPA entity, so no JPA type leaves the infrastructure layer.
 */
@Repository
@RequiredArgsConstructor
public class SettlementCategoryRepositoryAdapter implements SettlementCategoryRepository {

    private final SpringDataSettlementCategoryRepository categories;
    private final SettlementCategoryEntityMapper mapper;

    @Override
    public SettlementCategory save(SettlementCategory settlementCategory) {
        // System categories are changed only by migrations
        settlementCategory.ensureEditable();
        // Update the managed entity in place, so the version used for optimistic locking is kept
        SettlementCategoryEntity entity = categories.findById(settlementCategory.id().value())
                .map(existing -> {
                    mapper.copyToEntity(settlementCategory, existing);
                    return existing;
                })
                .orElseGet(() -> mapper.toNewEntity(settlementCategory));
        return mapper.toDomain(categories.save(entity));
    }

    @Override
    public Optional<SettlementCategory> findById(UserId ownerId, SettlementCategoryId id) {
        return categories.findById(id.value())
                .map(mapper::toDomain)
                .filter(category -> category.isAvailableTo(ownerId));
    }

    @Override
    public List<SettlementCategory> findAll(UserId ownerId) {
        return categories.findAllByUserIdIsNullOrUserId(ownerId.value()).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public void delete(UserId ownerId, SettlementCategoryId id) {
        categories.deleteByUserIdAndId(ownerId.value(), id.value());
    }
}
