package com.monetra.monetra.investment.api.mapper;

import com.monetra.monetra.investment.api.dto.InterestInvestmentMonthlyResponse;
import com.monetra.monetra.investment.api.dto.InvestmentTypeSummaryResponse;
import com.monetra.monetra.investment.api.dto.MarketPositionSummaryResponse;
import com.monetra.monetra.investment.api.dto.MonthlyInvestmentSaleSummaryResponse;
import com.monetra.monetra.investment.application.query.InterestInvestmentMonthlyValues;
import com.monetra.monetra.investment.application.query.InvestmentTypeSummary;
import com.monetra.monetra.investment.application.query.MarketPositionSummary;
import com.monetra.monetra.investment.application.query.MonthlyInvestmentSaleSummary;
import com.monetra.monetra.investment.domain.model.InvestmentId;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/**
 * Maps the chart summaries of investments and sales to responses.
 */
@Mapper
public interface InvestmentSummaryApiMapper {

    List<InvestmentTypeSummaryResponse> toTypeSummaryResponses(List<InvestmentTypeSummary> summaries);

    List<MarketPositionSummaryResponse> toMarketPositionResponses(List<MarketPositionSummary> summaries);

    List<InterestInvestmentMonthlyResponse> toInterestMonthlyResponses(List<InterestInvestmentMonthlyValues> values);

    List<MonthlyInvestmentSaleSummaryResponse> toMonthlySaleSummaryResponses(List<MonthlyInvestmentSaleSummary> summaries);

    InvestmentTypeSummaryResponse toResponse(InvestmentTypeSummary summary);

    MarketPositionSummaryResponse toResponse(MarketPositionSummary summary);

    @Mapping(target = "investmentId", source = "id")
    InterestInvestmentMonthlyResponse toResponse(InterestInvestmentMonthlyValues values);

    InterestInvestmentMonthlyResponse.MonthValue toResponse(InterestInvestmentMonthlyValues.MonthValue value);

    MonthlyInvestmentSaleSummaryResponse toResponse(MonthlyInvestmentSaleSummary summary);

    default String toString(InvestmentId id) {
        return id != null ? id.asString() : null;
    }
}
