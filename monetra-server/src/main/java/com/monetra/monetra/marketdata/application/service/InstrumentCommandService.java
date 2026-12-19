package com.monetra.monetra.marketdata.application.service;

import com.monetra.monetra.marketdata.application.port.in.AddInstrumentCommand;
import com.monetra.monetra.marketdata.application.port.in.AddInstrumentUseCase;
import com.monetra.monetra.marketdata.application.port.in.ChangeInstrumentIconUseCase;
import com.monetra.monetra.marketdata.application.port.in.RefreshInstrumentPricesUseCase;
import com.monetra.monetra.marketdata.application.port.in.RemoveInstrumentIconUseCase;
import com.monetra.monetra.marketdata.application.port.in.RemoveInstrumentUseCase;
import com.monetra.monetra.marketdata.application.port.in.ReviseInstrumentCommand;
import com.monetra.monetra.marketdata.application.port.in.ReviseInstrumentUseCase;
import com.monetra.monetra.marketdata.application.port.out.InstrumentIconRepository;
import com.monetra.monetra.marketdata.application.port.out.InstrumentRepository;
import com.monetra.monetra.marketdata.application.port.out.MarketPriceProvider;
import com.monetra.monetra.marketdata.application.port.out.MarketQuote;
import com.monetra.monetra.marketdata.application.port.out.QuoteRequest;
import com.monetra.monetra.marketdata.application.query.InstrumentView;
import com.monetra.monetra.marketdata.domain.exception.InstrumentAlreadyExistsException;
import com.monetra.monetra.marketdata.domain.exception.InstrumentNotFoundException;
import com.monetra.monetra.marketdata.domain.model.IconContent;
import com.monetra.monetra.marketdata.domain.model.Instrument;
import com.monetra.monetra.marketdata.domain.model.InstrumentId;
import com.monetra.monetra.marketdata.domain.model.InstrumentPrice;
import com.monetra.monetra.marketdata.domain.model.InstrumentQuote;
import com.monetra.monetra.shared.domain.exception.DomainException;
import com.monetra.monetra.shared.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionOperations;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Write side of the marketdata module. Every price change is saved and its
 * {@link com.monetra.monetra.marketdata.domain.event.InstrumentPriceUpdated} published in one transaction,
 * so the event publication registry delivers it to the investment module even after a crash.
 */
@Service
@Transactional
@RequiredArgsConstructor
public class InstrumentCommandService implements AddInstrumentUseCase,
        ReviseInstrumentUseCase,
        RemoveInstrumentUseCase,
        RefreshInstrumentPricesUseCase,
        ChangeInstrumentIconUseCase,
        RemoveInstrumentIconUseCase {

    private static final Logger log = LoggerFactory.getLogger(InstrumentCommandService.class);

    private final InstrumentRepository instrumentRepository;
    private final InstrumentIconRepository iconRepository;
    private final MarketPriceProvider marketPriceProvider;
    private final ApplicationEventPublisher eventPublisher;
    private final TransactionOperations transactionOperations;
    private final Clock clock;

    @Override
    public InstrumentView add(AddInstrumentCommand command) {
        if (instrumentRepository.existsByCode(command.ownerId(), command.code())) {
            throw new InstrumentAlreadyExistsException(command.code());
        }
        Instrument instrument = Instrument.add(command.ownerId(), command.market(), command.code(), command.name(),
                command.price(), clock.instant());
        Instrument saved = instrumentRepository.save(instrument);
        eventPublisher.publishEvent(saved.priceUpdatedEvent());
        return InstrumentView.from(saved);
    }

    @Override
    public InstrumentView revise(ReviseInstrumentCommand command) {
        Instrument instrument = load(command.ownerId(), command.id());
        Instant now = clock.instant();
        instrument.revise(command.market(), command.name(), now);
        boolean priceChanged = instrument.changePriceManually(command.price(), now);
        Instrument saved = instrumentRepository.save(instrument);
        if (priceChanged) {
            eventPublisher.publishEvent(saved.priceUpdatedEvent());
        }
        return InstrumentView.from(saved);
    }

    @Override
    public void remove(UserId ownerId, InstrumentId id) {
        Instrument instrument = load(ownerId, id);
        instrumentRepository.delete(ownerId, id);
        eventPublisher.publishEvent(instrument.removedEvent());
    }

    /**
     * Prices are fetched outside a transaction (providers can be slow); the new prices are saved and their
     * events published together in one short transaction at the end.
     */
    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public Result refresh(UserId ownerId, Collection<InstrumentId> ids) {
        List<Instrument> updated = new ArrayList<>();
        List<UUID> failed = new ArrayList<>();
        for (Instrument instrument : instrumentRepository.findAllByIds(ownerId, ids)) {
            Optional<InstrumentQuote> quote = fetchQuote(instrument);
            if (quote.isEmpty()) {
                failed.add(instrument.id().value());
                continue;
            }
            try {
                if (instrument.applyMarketQuote(quote.get(), clock.instant())) {
                    updated.add(instrument);
                }
            } catch (DomainException ex) {
                // e.g. the provider quotes the instrument in another currency
                log.warn("Price of {} not applied: {}", instrument, ex.getMessage());
                failed.add(instrument.id().value());
            }
        }
        List<InstrumentView> refreshed = transactionOperations.execute(status -> {
            List<Instrument> saved = instrumentRepository.saveAll(updated);
            saved.forEach(instrument -> eventPublisher.publishEvent(instrument.priceUpdatedEvent()));
            return saved.stream().map(InstrumentView::from).toList();
        });
        return new Result(refreshed == null ? List.of() : refreshed, failed);
    }

    @Override
    public InstrumentView changeIcon(UserId ownerId, InstrumentId id, IconContent content) {
        Instrument instrument = load(ownerId, id);
        iconRepository.save(id, content);
        instrument.changeIcon(content.contentType(), clock.instant());
        return InstrumentView.from(instrumentRepository.save(instrument));
    }

    @Override
    public InstrumentView removeIcon(UserId ownerId, InstrumentId id) {
        Instrument instrument = load(ownerId, id);
        if (!instrument.removeIcon(clock.instant())) {
            return InstrumentView.from(instrument);
        }
        iconRepository.delete(id);
        return InstrumentView.from(instrumentRepository.save(instrument));
    }

    private Optional<InstrumentQuote> fetchQuote(Instrument instrument) {
        QuoteRequest request = new QuoteRequest(instrument.market(), instrument.code(), instrument.currency());
        Optional<MarketQuote> quote = marketPriceProvider.fetchQuote(request);
        try {
            return quote.map(q -> new InstrumentQuote(InstrumentPrice.of(q.price(), q.currency()), q.quotedAt(),
                    q.origin()));
        } catch (DomainException ex) {
            // e.g. the provider returned zero
            log.warn("Provider returned an unusable price for {}: {}", instrument, ex.getMessage());
            return Optional.empty();
        }
    }

    private Instrument load(UserId ownerId, InstrumentId id) {
        return instrumentRepository.findById(ownerId, id).orElseThrow(() -> new InstrumentNotFoundException(id));
    }
}
