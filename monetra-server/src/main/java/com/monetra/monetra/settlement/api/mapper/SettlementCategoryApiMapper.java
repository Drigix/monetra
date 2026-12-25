package com.monetra.monetra.settlement.api.mapper;

import com.monetra.monetra.settlement.api.dto.SettlementCategoryResponse;
import com.monetra.monetra.settlement.application.query.SettlementCategoryView;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper
public interface SettlementCategoryApiMapper {

    SettlementCategoryResponse toResponse(SettlementCategoryView view);

    List<SettlementCategoryResponse> toResponses(List<SettlementCategoryView> views);
}
