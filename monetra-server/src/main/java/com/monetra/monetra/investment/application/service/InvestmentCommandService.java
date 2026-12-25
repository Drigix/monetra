package com.monetra.monetra.investment.application.service;

import com.monetra.monetra.investment.application.port.in.ApplyInstrumentPriceCommand;
import com.monetra.monetra.investment.application.port.in.ApplyInstrumentPriceUseCase;
import com.monetra.monetra.investment.application.port.in.DeleteInvestmentUseCase;
import com.monetra.monetra.investment.application.port.in.DetachInstrumentUseCase;
import com.monetra.monetra.investment.application.port.in.OpenInvestmentCommand;
import com.monetra.monetra.investment.application.port.in.OpenInvestmentUseCase;
import com.monetra.monetra.investment.application.port.in.RefreshLinkPricesUseCase;
import com.monetra.monetra.investment.application.port.in.ReviseInvestmentCommand;
import com.monetra.monetra.investment.application.port.in.ReviseInvestmentUseCase;
import com.monetra.monetra.investment.application.port.in.SellInvestmentCommand;
import com.monetra.monetra.investment.application.port.in.SellInvestmentUseCase;
import com.monetra.monetra.investment.application.port.in.SetManualPriceCommand;
import com.monetra.monetra.investment.application.port.in.SetManualPriceUseCase;
import com.monetra.monetra.investment.application.port.out.InvestmentRepository;
import com.monetra.monetra.investment.application.port.out.InvestmentSaleRepository;
import com.monetra.monetra.investment.application.port.out.LinkPriceFetcher;
import com.monetra.monetra.investment.application.query.InvestmentSaleView;
import com.monetra.monetra.investment.application.query.InvestmentView;
import com.monetra.monetra.investment.domain.exception.InvestmentNotFoundException;
import com.monetra.monetra.investment.domain.model.ForeignPriceAdjustment;
import com.monetra.monetra.investment.domain.model.Investment;
import com.monetra.monetra.investment.domain.model.InvestmentId;
import com.monetra.monetra.investment.domain.model.InvestmentSale;
import com.monetra.monetra.investment.domain.model.LinkPriceSource;
import com.monetra.monetra.investment.domain.model.MarketValuation;
import com.monetra.monetra.investment.domain.model.PriceQuote;
import com.monetra.monetra.investment.domain.model.UnitPrice;
import com.monetra.monetra.shared.domain.model.Currency;
import com.monetra.monetra.shared.domain.exception.DomainException;
import com.monetra.monetra.shared.domain.model.InstrumentCode;
import com.monetra.monetra.shared.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Write side of the investment module, including the sale: a sale is saved, the investment removed
 * and {@link com.monetra.monetra.investment.domain.event.InvestmentSold} published in one transaction.
 */
@Service
@Transactional
@RequiredArgsConstructor
public class InvestmentCommandService implements OpenInvestmentUseCase,
        ReviseInvestmentUseCase,
        DeleteInvestmentUseCase,
        SellInvestmentUseCase,
        SetManualPriceUseCase,
        RefreshLinkPricesUseCase,
        ApplyInstrumentPriceUseCase,
        DetachInstrumentUseCase {

    private static final Logger log = LoggerFactory.getLogger(InvestmentCommandService.class);

    private final InvestmentRepository investmentRepository;
    private final InvestmentSaleRepository saleRepository;
    private final LinkPriceFetcher linkPriceFetcher;
    private final ApplicationEventPublisher eventPublisher;
    private final Clock clock;
    private final ForeignPriceAdjustment foreignPriceAdjustment;

    @Override
    public InvestmentView open(OpenInvestmentCommand command) {
        Investment investment = Investment.open(
                command.ownerId(),
                command.type(),
                command.description(),
                command.link(),
                command.purchaseDate(),
                command.valuation(),
                clock.instant());
        return view(investmentRepository.save(investment));
    }

    @Override
    public InvestmentView revise(ReviseInvestmentCommand command) {
        Investment investment = load(command.ownerId(), command.investmentId());
        investment.revise(command.description(), command.link(), command.purchaseDate(), command.valuation(),
                clock.instant());
        return view(investmentRepository.save(investment));
    }

    @Override
    public void delete(UserId ownerId, InvestmentId investmentId) {
        load(ownerId, investmentId);
        investmentRepository.delete(ownerId, investmentId);
    }

    @Override
    public InvestmentSaleView sell(SellInvestmentCommand command) {
        Investment investment = load(command.ownerId(), command.investmentId());
        InvestmentSale sale = investment.sell(command.saleValue(), command.saleDate(), clock.instant());
        InvestmentSale saved = saleRepository.save(sale);
        investmentRepository.delete(command.ownerId(), command.investmentId());
        // Delivered to the settlement module after commit (Spring Modulith event publication registry)
        eventPublisher.publishEvent(saved.toEvent());
        return InvestmentSaleView.from(saved);
    }

    @Override
    public InvestmentView setManualPrice(SetManualPriceCommand command) {
        Investment investment = load(command.ownerId(), command.investmentId());
        Instant now = clock.instant();
        Currency currency = command.currency() != null ? command.currency() : investment.priceCurrency();
        investment.setManualPrice(new PriceQuote(UnitPrice.of(command.unitPrice(), currency), now), now);
        return view(investmentRepository.save(investment));
    }

    /**
     * Runs without a surrounding transaction, so slow price links do not keep a database transaction open.
     * The investments are read first, the prices fetched, and the changed investments saved at the end.
     */
    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public Result refreshLinkPrices(UserId ownerId, Collection<InvestmentId> investmentIds) {
        List<Investment> updated = new ArrayList<>();
        List<UUID> failed = new ArrayList<>();
        for (Investment investment : investmentRepository.findAllByIds(ownerId, investmentIds)) {
            Optional<LinkPriceSource> source = linkSource(investment);
            if (source.isEmpty()) {
                continue;
            }
            Instant now = clock.instant();
            Optional<PriceQuote> quote = fetchQuote(source.get(), investment, now);
            if (quote.isPresent() && investment.applyLinkPrice(quote.get(), now)) {
                updated.add(investment);
            } else if (quote.isEmpty()) {
                failed.add(investment.id().value());
            }
        }
        List<InvestmentView> refreshed = investmentRepository.saveAll(updated).stream().map(this::view).toList();
        return new Result(refreshed, failed);
    }

    @Override
    public List<InvestmentView> applyInstrumentPrice(ApplyInstrumentPriceCommand command) {
        Instant now = clock.instant();
        PriceQuote quote = new PriceQuote(command.unitPrice(), command.quotedAt());
        List<Investment> updated = investmentRepository.findAllByInstrument(command.ownerId(), command.code())
                .stream()
                .filter(investment -> isInPriceCurrency(investment, quote))
                .filter(investment -> investment.applyInstrumentPrice(command.code(), quote, now))
                .toList();
        return investmentRepository.saveAll(updated).stream().map(this::view).toList();
    }

    /**
     * Prices are not converted: an investment whose price currency differs from the instrument currency
     * keeps its price. The investment currency does not matter (a USD stock can be bought for PLN).
     * Skipping it (instead of failing) keeps the listener from being retried forever.
     */
    private static boolean isInPriceCurrency(Investment investment, PriceQuote quote) {
        if (investment.priceCurrency() == quote.currency()) {
            return true;
        }
        log.warn("Skipped price {} of instrument for investment {} with prices in {}", quote.unitPrice(),
                investment.id(), investment.priceCurrency());
        return false;
    }

    @Override
    public void detachInstrument(UserId ownerId, InstrumentCode code) {
        Instant now = clock.instant();
        List<Investment> attached = investmentRepository.findAllByInstrument(ownerId, code);
        attached.forEach(investment -> investment.detachInstrument(now));
        investmentRepository.saveAll(attached);
    }

    private Optional<PriceQuote> fetchQuote(LinkPriceSource source, Investment investment, Instant now) {
        Optional<BigDecimal> price = linkPriceFetcher.fetchUnitPrice(source.url());
        try {
            return price.map(value -> new PriceQuote(UnitPrice.of(value, investment.priceCurrency()), now));
        } catch (DomainException ex) {
            // e.g. the link returned zero or a negative number
            return Optional.empty();
        }
    }

    private static Optional<LinkPriceSource> linkSource(Investment investment) {
        if (investment.valuation() instanceof MarketValuation market
                && market.priceSource() instanceof LinkPriceSource source) {
            return Optional.of(source);
        }
        return Optional.empty();
    }

    private InvestmentView view(Investment investment) {
        return InvestmentView.from(investment, LocalDate.now(clock), foreignPriceAdjustment);
    }

    private Investment load(UserId ownerId, InvestmentId id) {
        return investmentRepository.findById(ownerId, id)
                .orElseThrow(() -> new InvestmentNotFoundException(id));
    }
}
