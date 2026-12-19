package com.monetra.monetra.marketdata.application.port.in;

import com.monetra.monetra.marketdata.domain.model.IconContent;
import com.monetra.monetra.marketdata.domain.model.InstrumentId;
import com.monetra.monetra.shared.domain.model.UserId;

public interface GetInstrumentIconUseCase {

    IconContent getIcon(UserId ownerId, InstrumentId id);
}
