package com.monetra.monetra.investment.api.rest;

import com.monetra.monetra.investment.api.dto.InvestmentSaleResponse;
import com.monetra.monetra.investment.api.mapper.InvestmentApiMapper;
import com.monetra.monetra.investment.application.port.in.ListInvestmentSalesUseCase;
import com.monetra.monetra.shared.api.CurrentUserId;
import com.monetra.monetra.shared.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/**
 * Sold investments of the current user (the old {@code /api/sold-investment}), read-only.
 * Sales are created through {@code POST /api/investment/{id}/sale}.
 */
@RestController
@RequestMapping("/api/investment-sale")
@RequiredArgsConstructor
public class InvestmentSaleController {

    private final ListInvestmentSalesUseCase listInvestmentSalesUseCase;
    private final InvestmentApiMapper mapper;

    /**
     * Sales with a sale date from {@code from} to {@code to}, both included, format {@code yyyy-MM-dd}.
     */
    @GetMapping
    public List<InvestmentSaleResponse> list(@CurrentUserId UserId userId,
                                             @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                             @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return mapper.toSaleResponses(listInvestmentSalesUseCase.listSales(userId, from, to));
    }
}
