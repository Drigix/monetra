package com.monetra.monetra.investment.api.mapper;

import com.monetra.monetra.investment.api.dto.InvestmentResponse;
import com.monetra.monetra.investment.api.dto.InvestmentSaleResponse;
import com.monetra.monetra.investment.api.dto.RefreshLinkPricesResponse;
import com.monetra.monetra.investment.application.port.in.RefreshLinkPricesUseCase;
import com.monetra.monetra.investment.application.query.InvestmentSaleView;
import com.monetra.monetra.investment.application.query.InvestmentView;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper
public interface InvestmentApiMapper {

    @Mapping(target = "linkUrl", source = "link")
    @Mapping(target = "annualRate", source = "annualRatePercent")
    InvestmentResponse toResponse(InvestmentView view);

    List<InvestmentResponse> toResponses(List<InvestmentView> views);

    @Mapping(target = "linkUrl", source = "link")
    InvestmentSaleResponse toResponse(InvestmentSaleView view);

    List<InvestmentSaleResponse> toSaleResponses(List<InvestmentSaleView> views);

    RefreshLinkPricesResponse toResponse(RefreshLinkPricesUseCase.Result result);
}
