package com.monetra.monetra.investment.api.rest;

import com.monetra.monetra.investment.api.dto.CreateInvestmentRequest;
import com.monetra.monetra.investment.api.dto.InvestmentResponse;
import com.monetra.monetra.investment.api.dto.InvestmentSaleResponse;
import com.monetra.monetra.investment.api.dto.RefreshLinkPricesRequest;
import com.monetra.monetra.investment.api.dto.RefreshLinkPricesResponse;
import com.monetra.monetra.investment.api.dto.SellInvestmentRequest;
import com.monetra.monetra.investment.api.dto.SetManualPriceRequest;
import com.monetra.monetra.investment.api.dto.UpdateInvestmentRequest;
import com.monetra.monetra.investment.api.mapper.InvestmentApiMapper;
import com.monetra.monetra.investment.application.port.in.DeleteInvestmentUseCase;
import com.monetra.monetra.investment.application.port.in.GetInvestmentUseCase;
import com.monetra.monetra.investment.application.port.in.ListActiveInvestmentsUseCase;
import com.monetra.monetra.investment.application.port.in.OpenInvestmentCommand;
import com.monetra.monetra.investment.application.port.in.OpenInvestmentUseCase;
import com.monetra.monetra.investment.application.port.in.RefreshLinkPricesUseCase;
import com.monetra.monetra.investment.application.port.in.ReviseInvestmentCommand;
import com.monetra.monetra.investment.application.port.in.ReviseInvestmentUseCase;
import com.monetra.monetra.investment.application.port.in.SellInvestmentCommand;
import com.monetra.monetra.investment.application.port.in.SellInvestmentUseCase;
import com.monetra.monetra.investment.application.port.in.SetManualPriceCommand;
import com.monetra.monetra.investment.application.port.in.SetManualPriceUseCase;
import com.monetra.monetra.investment.domain.model.InvestmentDescription;
import com.monetra.monetra.investment.domain.model.InvestmentId;
import com.monetra.monetra.investment.domain.model.UnitPrice;
import com.monetra.monetra.investment.domain.model.ValuationKind;
import com.monetra.monetra.shared.api.CurrentUserId;
import com.monetra.monetra.shared.domain.model.ExternalLink;
import com.monetra.monetra.shared.domain.model.Money;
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

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

import static com.monetra.monetra.investment.api.mapper.ValuationRequestMapper.currency;
import static com.monetra.monetra.investment.api.mapper.ValuationRequestMapper.toValuation;

/**
 * Investments of the current user (the old {@code /api/settlement-saving}). Dates use {@code yyyy-MM-dd}.
 */
@RestController
@RequestMapping("/api/investment")
@RequiredArgsConstructor
public class InvestmentController {

    private final OpenInvestmentUseCase openInvestmentUseCase;
    private final ReviseInvestmentUseCase reviseInvestmentUseCase;
    private final DeleteInvestmentUseCase deleteInvestmentUseCase;
    private final SellInvestmentUseCase sellInvestmentUseCase;
    private final SetManualPriceUseCase setManualPriceUseCase;
    private final RefreshLinkPricesUseCase refreshLinkPricesUseCase;
    private final GetInvestmentUseCase getInvestmentUseCase;
    private final ListActiveInvestmentsUseCase listActiveInvestmentsUseCase;
    private final InvestmentApiMapper mapper;
    private final Clock clock;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InvestmentResponse create(@CurrentUserId UserId userId,
                                     @Valid @RequestBody CreateInvestmentRequest request) {
        OpenInvestmentCommand command = new OpenInvestmentCommand(
                userId,
                request.type(),
                new InvestmentDescription(request.description()),
                ExternalLink.ofNullable(request.linkUrl()),
                request.purchaseDate(),
                toValuation(request.type().valuationKind(), request));
        return mapper.toResponse(openInvestmentUseCase.open(command));
    }

    @GetMapping("/{id}")
    public InvestmentResponse get(@CurrentUserId UserId userId, @PathVariable String id) {
        return mapper.toResponse(getInvestmentUseCase.get(userId, InvestmentId.of(id)));
    }

    /**
     * Investments active on {@code date} (today when not given), valued on that day
     * (old {@code GET /api/settlement-saving/:toDate}).
     */
    @GetMapping
    public List<InvestmentResponse> listActive(@CurrentUserId UserId userId,
                                               @RequestParam(required = false)
                                               @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        LocalDate valuedAt = date != null ? date : LocalDate.now(clock);
        return mapper.toResponses(listActiveInvestmentsUseCase.listActive(userId, valuedAt));
    }

    @PutMapping("/{id}")
    public InvestmentResponse update(@CurrentUserId UserId userId,
                                     @PathVariable String id,
                                     @Valid @RequestBody UpdateInvestmentRequest request) {
        InvestmentId investmentId = InvestmentId.of(id);
        // The valuation kind follows the stored type, which never changes
        ValuationKind kind = getInvestmentUseCase.get(userId, investmentId).valuationKind();
        ReviseInvestmentCommand command = new ReviseInvestmentCommand(
                userId,
                investmentId,
                new InvestmentDescription(request.description()),
                ExternalLink.ofNullable(request.linkUrl()),
                request.purchaseDate(),
                toValuation(kind, request));
        return mapper.toResponse(reviseInvestmentUseCase.revise(command));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@CurrentUserId UserId userId, @PathVariable String id) {
        deleteInvestmentUseCase.delete(userId, InvestmentId.of(id));
    }

    /**
     * Sells the whole investment; the realized result is recorded as an income or expense.
     */
    @PostMapping("/{id}/sale")
    @ResponseStatus(HttpStatus.CREATED)
    public InvestmentSaleResponse sell(@CurrentUserId UserId userId,
                                       @PathVariable String id,
                                       @Valid @RequestBody SellInvestmentRequest request) {
        SellInvestmentCommand command = new SellInvestmentCommand(
                userId,
                InvestmentId.of(id),
                Money.of(request.saleValue(), currency(request.currency())),
                request.saleDate());
        return mapper.toResponse(sellInvestmentUseCase.sell(command));
    }

    /**
     * Sets the current unit price of an investment with a manual price.
     */
    @PutMapping("/{id}/price")
    public InvestmentResponse setManualPrice(@CurrentUserId UserId userId,
                                             @PathVariable String id,
                                             @Valid @RequestBody SetManualPriceRequest request) {
        SetManualPriceCommand command = new SetManualPriceCommand(
                userId,
                InvestmentId.of(id),
                UnitPrice.of(request.unitPrice(), currency(request.currency())));
        return mapper.toResponse(setManualPriceUseCase.setManualPrice(command));
    }

    /**
     * Reads the current price from the link of each given investment
     * (old {@code PUT /api/settlement-saving/refresh-prices/gold-silver}).
     */
    @PostMapping("/refresh-prices")
    public RefreshLinkPricesResponse refreshLinkPrices(@CurrentUserId UserId userId,
                                                       @Valid @RequestBody RefreshLinkPricesRequest request) {
        List<InvestmentId> ids = request.ids().stream().map(InvestmentId::new).toList();
        return mapper.toResponse(refreshLinkPricesUseCase.refreshLinkPrices(userId, ids));
    }
}
