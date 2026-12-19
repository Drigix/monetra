package com.monetra.monetra.marketdata.api.mapper;

import com.monetra.monetra.marketdata.api.dto.InstrumentResponse;
import com.monetra.monetra.marketdata.api.dto.RefreshInstrumentPricesResponse;
import com.monetra.monetra.marketdata.application.port.in.RefreshInstrumentPricesUseCase;
import com.monetra.monetra.marketdata.application.query.InstrumentView;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper
public interface InstrumentApiMapper {

    @Mapping(target = "iconUrl", expression = "java(iconUrl(view))")
    InstrumentResponse toResponse(InstrumentView view);

    List<InstrumentResponse> toResponses(List<InstrumentView> views);

    RefreshInstrumentPricesResponse toResponse(RefreshInstrumentPricesUseCase.Result result);

    default String iconUrl(InstrumentView view) {
        if (!view.hasIcon()) {
            return null;
        }
        return "/api/instrument/" + view.id() + "/icon?v=" + view.iconUploadedAt().toEpochMilli();
    }
}
