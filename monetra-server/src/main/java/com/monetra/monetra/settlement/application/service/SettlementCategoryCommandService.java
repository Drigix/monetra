package com.monetra.monetra.settlement.application.service;

import com.monetra.monetra.settlement.application.port.in.CreateSettlementCategoryCommand;
import com.monetra.monetra.settlement.application.port.in.CreateSettlementCategoryUseCase;
import com.monetra.monetra.settlement.application.port.in.DeleteSettlementCategoryUseCase;
import com.monetra.monetra.settlement.application.port.in.UpdateSettlementCategoryCommand;
import com.monetra.monetra.settlement.application.port.in.UpdateSettlementCategoryUseCase;
import com.monetra.monetra.settlement.application.port.out.SettlementCategoryRepository;
import com.monetra.monetra.settlement.application.query.SettlementCategoryView;
import com.monetra.monetra.settlement.domain.exception.SettlementCategoryNotFoundException;
import com.monetra.monetra.settlement.domain.model.SettlementCategory;
import com.monetra.monetra.settlement.domain.model.SettlementCategoryId;
import com.monetra.monetra.shared.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Write side of settlement categories. Users can change only their own categories.
 */
@Service
@Transactional
@RequiredArgsConstructor
public class SettlementCategoryCommandService implements CreateSettlementCategoryUseCase,
        UpdateSettlementCategoryUseCase,
        DeleteSettlementCategoryUseCase {

    private final SettlementCategoryRepository settlementCategoryRepository;

    @Override
    public SettlementCategoryView create(CreateSettlementCategoryCommand command) {
        SettlementCategory category = SettlementCategory.create(
                command.ownerId(), command.name(), command.description(), command.icon());
        return SettlementCategoryView.from(settlementCategoryRepository.save(category));
    }

    @Override
    public SettlementCategoryView update(UpdateSettlementCategoryCommand command) {
        SettlementCategory category = load(command.ownerId(), command.categoryId());
        category.revise(command.name(), command.description(), command.icon());
        return SettlementCategoryView.from(settlementCategoryRepository.save(category));
    }

    @Override
    public void delete(UserId ownerId, SettlementCategoryId categoryId) {
        load(ownerId, categoryId).ensureEditable();
        settlementCategoryRepository.delete(ownerId, categoryId);
    }

    private SettlementCategory load(UserId ownerId, SettlementCategoryId id) {
        return settlementCategoryRepository.findById(ownerId, id)
                .orElseThrow(() -> new SettlementCategoryNotFoundException(id));
    }
}
