package com.monetra.monetra.settlement.application.service;

import com.monetra.monetra.settlement.application.port.in.GetSettlementUseCase;
import com.monetra.monetra.settlement.application.port.in.ListSettlementsUseCase;
import com.monetra.monetra.settlement.application.port.in.SearchSettlementsUseCase;
import com.monetra.monetra.settlement.application.port.out.SettlementRepository;
import com.monetra.monetra.settlement.application.query.SettlementView;
import com.monetra.monetra.settlement.domain.exception.SettlementNotFoundException;
import com.monetra.monetra.settlement.domain.model.SettlementId;
import com.monetra.monetra.shared.domain.model.MonthRange;
import com.monetra.monetra.shared.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Read side of the settlement module. Grouped chart queries will be added here through a separate out port.
 */
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class SettlementQueryService implements GetSettlementUseCase,
        ListSettlementsUseCase,
        SearchSettlementsUseCase {

    private final SettlementRepository settlementRepository;

    @Override
    public SettlementView get(UserId ownerId, SettlementId settlementId) {
        return settlementRepository.findById(ownerId, settlementId)
                .map(SettlementView::from)
                .orElseThrow(() -> new SettlementNotFoundException(settlementId));
    }

    @Override
    public List<SettlementView> list(UserId ownerId, MonthRange range) {
        return settlementRepository.findAllInRange(ownerId, range).stream()
                .map(SettlementView::from)
                .toList();
    }

    @Override
    public List<SettlementView> search(UserId ownerId, String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        return settlementRepository.searchByDescription(ownerId, text.trim()).stream()
                .map(SettlementView::from)
                .toList();
    }
}
