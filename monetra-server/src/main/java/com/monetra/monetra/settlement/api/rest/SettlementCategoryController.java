package com.monetra.monetra.settlement.api.rest;

import com.monetra.monetra.settlement.api.dto.CreateSettlementCategoryRequest;
import com.monetra.monetra.settlement.api.dto.SettlementCategoryResponse;
import com.monetra.monetra.settlement.api.dto.UpdateSettlementCategoryRequest;
import com.monetra.monetra.settlement.api.mapper.SettlementCategoryApiMapper;
import com.monetra.monetra.settlement.application.port.in.CreateSettlementCategoryCommand;
import com.monetra.monetra.settlement.application.port.in.CreateSettlementCategoryUseCase;
import com.monetra.monetra.settlement.application.port.in.DeleteSettlementCategoryUseCase;
import com.monetra.monetra.settlement.application.port.in.ListSettlementCategoriesUseCase;
import com.monetra.monetra.settlement.application.port.in.UpdateSettlementCategoryCommand;
import com.monetra.monetra.settlement.application.port.in.UpdateSettlementCategoryUseCase;
import com.monetra.monetra.settlement.domain.model.SettlementCategoryDescription;
import com.monetra.monetra.settlement.domain.model.SettlementCategoryIcon;
import com.monetra.monetra.settlement.domain.model.SettlementCategoryId;
import com.monetra.monetra.settlement.domain.model.SettlementCategoryName;
import com.monetra.monetra.shared.api.CurrentUserId;
import com.monetra.monetra.shared.domain.model.UserId;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Categories of incomes and expenses: system ones, shared by all users, and the ones of the current user.
 */
@RestController
@RequestMapping("/api/settlement-category")
@RequiredArgsConstructor
public class SettlementCategoryController {

    private final CreateSettlementCategoryUseCase createSettlementCategoryUseCase;
    private final UpdateSettlementCategoryUseCase updateSettlementCategoryUseCase;
    private final DeleteSettlementCategoryUseCase deleteSettlementCategoryUseCase;
    private final ListSettlementCategoriesUseCase listSettlementCategoriesUseCase;
    private final SettlementCategoryApiMapper mapper;

    /**
     * Not sorted: the client orders the categories after translating the names of the system ones.
     */
    @GetMapping
    public List<SettlementCategoryResponse> list(@CurrentUserId UserId userId) {
        return mapper.toResponses(listSettlementCategoriesUseCase.list(userId));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SettlementCategoryResponse create(@CurrentUserId UserId userId,
                                             @Valid @RequestBody CreateSettlementCategoryRequest request) {
        CreateSettlementCategoryCommand command = new CreateSettlementCategoryCommand(
                userId,
                new SettlementCategoryName(request.name()),
                SettlementCategoryDescription.ofNullable(request.description()),
                new SettlementCategoryIcon(request.icon()));
        return mapper.toResponse(createSettlementCategoryUseCase.create(command));
    }

    @PutMapping("/{id}")
    public SettlementCategoryResponse update(@CurrentUserId UserId userId,
                                             @PathVariable String id,
                                             @Valid @RequestBody UpdateSettlementCategoryRequest request) {
        UpdateSettlementCategoryCommand command = new UpdateSettlementCategoryCommand(
                userId,
                SettlementCategoryId.of(id),
                new SettlementCategoryName(request.name()),
                SettlementCategoryDescription.ofNullable(request.description()),
                new SettlementCategoryIcon(request.icon()));
        return mapper.toResponse(updateSettlementCategoryUseCase.update(command));
    }

    /**
     * Deletes a category of the user; its settlements are kept, without a category.
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@CurrentUserId UserId userId, @PathVariable String id) {
        deleteSettlementCategoryUseCase.delete(userId, SettlementCategoryId.of(id));
    }
}
