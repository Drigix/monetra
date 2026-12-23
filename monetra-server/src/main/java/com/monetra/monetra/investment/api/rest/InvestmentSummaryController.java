package com.monetra.monetra.investment.api.rest;

import com.monetra.monetra.investment.api.dto.InterestInvestmentMonthlyResponse;
import com.monetra.monetra.investment.api.dto.InvestmentTypeSummaryResponse;
import com.monetra.monetra.investment.api.dto.MarketPositionSummaryResponse;
import com.monetra.monetra.investment.api.dto.MonthlyInvestmentSaleSummaryResponse;
import com.monetra.monetra.investment.api.mapper.InvestmentSummaryApiMapper;
import com.monetra.monetra.investment.application.port.in.SummarizeInvestmentSalesUseCase;
import com.monetra.monetra.investment.application.port.in.SummarizeInvestmentsUseCase;
import com.monetra.monetra.investment.domain.model.InvestmentType;
import com.monetra.monetra.shared.api.CurrentUserId;
import com.monetra.monetra.shared.domain.model.Currency;
import com.monetra.monetra.shared.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Grouped values of investments and sales for the charts. Only investments in the given currency are counted,
 * amounts in other currencies are not converted.
 */
@RestController
@RequestMapping("/api/investment-summary")
@RequiredArgsConstructor
public class InvestmentSummaryController {

    private final SummarizeInvestmentsUseCase summarizeInvestmentsUseCase;
    private final SummarizeInvestmentSalesUseCase summarizeInvestmentSalesUseCase;
    private final InvestmentSummaryApiMapper mapper;

    /**
     * Purchase and current value per type of the investments active today (portfolio chart).
     */
    @GetMapping("/by-type")
    public List<InvestmentTypeSummaryResponse> getByType(@CurrentUserId UserId userId,
                                                         @RequestParam(defaultValue = "PLN") Currency currency) {
        return mapper.toTypeSummaryResponses(summarizeInvestmentsUseCase.summarizeByType(userId, currency));
    }

    /**
     * Market investments active today grouped by instrument (by description without an instrument),
     * largest purchase value first.
     */
    @GetMapping("/market-positions")
    public List<MarketPositionSummaryResponse> getMarketPositions(@CurrentUserId UserId userId,
                                                                  @RequestParam(defaultValue = "PLN") Currency currency) {
        return mapper.toMarketPositionResponses(summarizeInvestmentsUseCase.summarizeMarketPositions(userId, currency));
    }

    /**
     * Value of each bond and deposit active in {@code year} at the end of every month of the year.
     */
    @GetMapping("/interest/monthly")
    public List<InterestInvestmentMonthlyResponse> getInterestMonthly(@CurrentUserId UserId userId,
                                                                      @RequestParam int year,
                                                                      @RequestParam(defaultValue = "PLN") Currency currency) {
        return mapper.toInterestMonthlyResponses(summarizeInvestmentsUseCase.summarizeInterestByMonth(userId, year, currency));
    }

    /**
     * Sales of every month of {@code year}, always 12 entries; all types when {@code type} is not given.
     */
    @GetMapping("/sales/monthly")
    public List<MonthlyInvestmentSaleSummaryResponse> getSalesMonthly(@CurrentUserId UserId userId,
                                                                      @RequestParam int year,
                                                                      @RequestParam(required = false) InvestmentType type,
                                                                      @RequestParam(defaultValue = "PLN") Currency currency) {
        return mapper.toMonthlySaleSummaryResponses(
                summarizeInvestmentSalesUseCase.summarizeByMonth(userId, year, type, currency));
    }
}
