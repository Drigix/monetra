package com.monetra.monetra.settlement.application.service;

import com.monetra.monetra.settlement.application.port.in.ListSettlementCategoriesUseCase;
import com.monetra.monetra.settlement.application.port.out.SettlementCategoryRepository;
import com.monetra.monetra.settlement.application.query.SettlementCategoryView;
import com.monetra.monetra.shared.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Read side of settlement categories.
 */
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class SettlementCategoryQueryService implements ListSettlementCategoriesUseCase {

    private final SettlementCategoryRepository settlementCategoryRepository;

    @Override
    public List<SettlementCategoryView> list(UserId ownerId) {
        return settlementCategoryRepository.findAll(ownerId).stream()
                .map(SettlementCategoryView::from)
                .toList();
    }
}
