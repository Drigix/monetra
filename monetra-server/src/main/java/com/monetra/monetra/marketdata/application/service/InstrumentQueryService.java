package com.monetra.monetra.marketdata.application.service;

import com.monetra.monetra.marketdata.application.port.in.GetInstrumentIconUseCase;
import com.monetra.monetra.marketdata.application.port.in.GetInstrumentUseCase;
import com.monetra.monetra.marketdata.application.port.in.ListInstrumentsUseCase;
import com.monetra.monetra.marketdata.application.port.out.InstrumentIconRepository;
import com.monetra.monetra.marketdata.application.port.out.InstrumentRepository;
import com.monetra.monetra.marketdata.application.query.InstrumentView;
import com.monetra.monetra.marketdata.domain.exception.InstrumentIconNotFoundException;
import com.monetra.monetra.marketdata.domain.exception.InstrumentNotFoundException;
import com.monetra.monetra.marketdata.domain.model.IconContent;
import com.monetra.monetra.marketdata.domain.model.Instrument;
import com.monetra.monetra.marketdata.domain.model.InstrumentId;
import com.monetra.monetra.marketdata.domain.model.InstrumentType;
import com.monetra.monetra.shared.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Read side of the marketdata module.
 */
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class InstrumentQueryService implements GetInstrumentUseCase,
        ListInstrumentsUseCase,
        GetInstrumentIconUseCase {

    private final InstrumentRepository instrumentRepository;
    private final InstrumentIconRepository iconRepository;

    @Override
    public InstrumentView get(UserId ownerId, InstrumentId id) {
        return InstrumentView.from(load(ownerId, id));
    }

    @Override
    public List<InstrumentView> list(UserId ownerId, InstrumentType type) {
        return instrumentRepository.findAll(ownerId, type).stream().map(InstrumentView::from).toList();
    }

    @Override
    public IconContent getIcon(UserId ownerId, InstrumentId id) {
        Instrument instrument = load(ownerId, id);
        if (instrument.icon().isEmpty()) {
            throw new InstrumentIconNotFoundException(id);
        }
        return iconRepository.find(id).orElseThrow(() -> new InstrumentIconNotFoundException(id));
    }

    private Instrument load(UserId ownerId, InstrumentId id) {
        return instrumentRepository.findById(ownerId, id).orElseThrow(() -> new InstrumentNotFoundException(id));
    }
}
