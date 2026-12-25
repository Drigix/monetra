package com.monetra.monetra.settlement.api.rest;

import com.monetra.monetra.settlement.api.dto.CreateSettlementRequest;
import com.monetra.monetra.settlement.api.dto.MonthlySettlementSummaryResponse;
import com.monetra.monetra.settlement.api.dto.SettlementResponse;
import com.monetra.monetra.settlement.api.dto.UpdateSettlementRequest;
import com.monetra.monetra.settlement.api.dto.YearlySettlementSummaryResponse;
import com.monetra.monetra.settlement.api.mapper.SettlementApiMapper;
import com.monetra.monetra.settlement.application.port.in.DeleteSettlementUseCase;
import com.monetra.monetra.settlement.application.port.in.ListSettlementsUseCase;
import com.monetra.monetra.settlement.application.port.in.RecordSettlementCommand;
import com.monetra.monetra.settlement.application.port.in.RecordSettlementUseCase;
import com.monetra.monetra.settlement.application.port.in.SearchSettlementsUseCase;
import com.monetra.monetra.settlement.application.port.in.SummarizeSettlementsUseCase;
import com.monetra.monetra.settlement.application.port.in.UpdateScope;
import com.monetra.monetra.settlement.application.port.in.UpdateSettlementCommand;
import com.monetra.monetra.settlement.application.port.in.UpdateSettlementUseCase;
import com.monetra.monetra.settlement.domain.model.SettlementCategoryId;
import com.monetra.monetra.settlement.domain.model.SettlementDescription;
import com.monetra.monetra.settlement.domain.model.SettlementId;
import com.monetra.monetra.shared.api.CurrentUserId;
import com.monetra.monetra.shared.domain.model.Currency;
import com.monetra.monetra.shared.domain.model.ExternalLink;
import com.monetra.monetra.shared.domain.model.Money;
import com.monetra.monetra.shared.domain.model.MonthRange;
import com.monetra.monetra.shared.domain.model.UserId;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

/**
 * Settlements of the current user (the old {@code /api/settlement}). Dates use {@code yyyy-MM-dd}.
 */
@RestController
@RequestMapping("/api/settlement")
@RequiredArgsConstructor
public class SettlementController {

    /** Used when the client does not send a currency. */
    private static final Currency DEFAULT_CURRENCY = Currency.PLN;

    private final RecordSettlementUseCase recordSettlementUseCase;
    private final UpdateSettlementUseCase updateSettlementUseCase;
    private final DeleteSettlementUseCase deleteSettlementUseCase;
    private final ListSettlementsUseCase listSettlementsUseCase;
    private final SearchSettlementsUseCase searchSettlementsUseCase;
    private final SummarizeSettlementsUseCase summarizeSettlementsUseCase;
    private final SettlementApiMapper mapper;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public List<SettlementResponse> create(@CurrentUserId UserId userId,
                                           @Valid @RequestBody CreateSettlementRequest request) {
        RecordSettlementCommand command = new RecordSettlementCommand(
                userId,
                request.type(),
                MonthRange.of(request.dateFrom(), request.dateTo()),
                categoryId(request.categoryId()),
                new SettlementDescription(request.description()),
                ExternalLink.ofNullable(request.linkUrl()),
                money(request.amount(), request.currency()));
        return mapper.toResponses(recordSettlementUseCase.record(command));
    }

    @PutMapping("/{id}")
    public SettlementResponse update(@CurrentUserId UserId userId,
                                     @PathVariable String id,
                                     @Valid @RequestBody UpdateSettlementRequest request) {
        YearMonth dateTo = request.dateTo() != null ? request.dateTo() : request.dateFrom();
        UpdateSettlementCommand command = new UpdateSettlementCommand(
                userId,
                SettlementId.of(id),
                request.scope() != null ? request.scope() : UpdateScope.SINGLE,
                MonthRange.of(request.dateFrom(), dateTo),
                categoryId(request.categoryId()),
                new SettlementDescription(request.description()),
                ExternalLink.ofNullable(request.linkUrl()),
                money(request.amount(), request.currency()));
        return mapper.toResponse(updateSettlementUseCase.update(command));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@CurrentUserId UserId userId,
                       @PathVariable String id,
                       @RequestParam(defaultValue = "SINGLE") UpdateScope scope) {
        deleteSettlementUseCase.delete(userId, SettlementId.of(id), scope);
    }

    /**
     * Entries whose description contains {@code text} (old {@code GET /api/settlement/:text}).
     */
    @GetMapping("/{text}")
    public List<SettlementResponse> search(@CurrentUserId UserId userId, @PathVariable String text) {
        return mapper.toResponses(searchSettlementsUseCase.search(userId, text));
    }

    /**
     * Entries from {@code fromDate} to {@code toDate}, both in format {@code yyyy-MM}
     * (old {@code GET /api/settlement/:fromDate/:toDate}).
     */
    @GetMapping("/{fromDate}/{toDate}")
    public List<SettlementResponse> list(@CurrentUserId UserId userId,
                                         @PathVariable @DateTimeFormat(pattern = "yyyy-MM") YearMonth fromDate,
                                         @PathVariable @DateTimeFormat(pattern = "yyyy-MM") YearMonth toDate) {
        return mapper.toResponses(listSettlementsUseCase.list(userId, MonthRange.of(fromDate, toDate)));
    }

    /**
     * Incomes and expenses of every month of {@code year} in {@code currency}, always 12 entries.
     */
    @GetMapping("/summary/monthly")
    public List<MonthlySettlementSummaryResponse> getMonthlySettlementSummary(
            @CurrentUserId UserId userId,
            @RequestParam int year,
            @RequestParam(defaultValue = "PLN") Currency currency) {
        return mapper.toMonthlySummaryResponses(summarizeSettlementsUseCase.summarizeByMonth(userId, year, currency));
    }

    /**
     * Incomes and expenses of every given year in {@code currency}, e.g. {@code ?years=2024,2025}.
     */
    @GetMapping("/summary/yearly")
    public List<YearlySettlementSummaryResponse> getYearlySettlementSummary(
            @CurrentUserId UserId userId,
            @RequestParam List<Integer> years,
            @RequestParam(defaultValue = "PLN") Currency currency) {
        return mapper.toYearlySummaryResponses(summarizeSettlementsUseCase.summarizeByYear(userId, years, currency));
    }

    private static SettlementCategoryId categoryId(UUID value) {
        return value != null ? new SettlementCategoryId(value) : null;
    }

    private static Money money(BigDecimal amount, Currency currency) {
        return Money.of(amount, currency != null ? currency : DEFAULT_CURRENCY);
    }
}
