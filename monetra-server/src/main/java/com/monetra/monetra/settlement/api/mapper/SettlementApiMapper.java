package com.monetra.monetra.settlement.api.mapper;

import com.monetra.monetra.settlement.api.dto.SettlementResponse;
import com.monetra.monetra.settlement.application.query.SettlementView;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper
public interface SettlementApiMapper {

    @Mapping(target = "linkUrl", source = "link")
    SettlementResponse toResponse(SettlementView view);

    List<SettlementResponse> toResponses(List<SettlementView> views);
}
