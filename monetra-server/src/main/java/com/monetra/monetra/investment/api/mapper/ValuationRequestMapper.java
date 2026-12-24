package com.monetra.monetra.investment.api.mapper;

import com.monetra.monetra.investment.api.dto.ValuationFields;
import com.monetra.monetra.investment.domain.model.InstrumentPriceSource;
import com.monetra.monetra.investment.domain.model.InterestRate;
import com.monetra.monetra.investment.domain.model.InterestValuation;
import com.monetra.monetra.investment.domain.model.LinkPriceSource;
import com.monetra.monetra.investment.domain.model.ManualPriceSource;
import com.monetra.monetra.investment.domain.model.MarketValuation;
import com.monetra.monetra.investment.domain.model.NominalValuation;
import com.monetra.monetra.investment.domain.model.PriceRefreshUrl;
import com.monetra.monetra.investment.domain.model.PriceSource;
import com.monetra.monetra.investment.domain.model.UnitPrice;
import com.monetra.monetra.investment.domain.model.Valuation;
import com.monetra.monetra.investment.domain.model.ValuationKind;
import com.monetra.monetra.shared.domain.exception.DomainValidationException;
import com.monetra.monetra.shared.domain.model.Currency;
import com.monetra.monetra.shared.domain.model.InstrumentCode;
import com.monetra.monetra.shared.domain.model.Money;

/**
 * Builds the domain {@link Valuation} from request fields. Written by hand because the fields needed
 * depend on the valuation kind. Missing fields are reported as a validation error (HTTP 400).
 */
public final class ValuationRequestMapper {

    /** Used when the client does not send a currency, as in the settlement API. */
    public static final Currency DEFAULT_CURRENCY = Currency.PLN;

    private ValuationRequestMapper() {
    }

    public static Valuation toValuation(ValuationKind kind, ValuationFields fields) {
        Currency currency = currency(fields.currency());
        Money purchaseValue = Money.of(fields.purchaseValue(), currency);
        return switch (kind) {
            case MARKET -> MarketValuation.of(
                    purchaseValue,
                    UnitPrice.of(require(fields.averagePurchasePrice(), "averagePurchasePrice"),
                            fields.priceCurrency() != null ? fields.priceCurrency() : currency),
                    toPriceSource(fields));
            case INTEREST -> new InterestValuation(
                    purchaseValue,
                    new InterestRate(require(fields.annualRate(), "annualRate")),
                    require(fields.capitalization(), "capitalization"),
                    require(fields.maturityDate(), "maturityDate"));
            case NOMINAL -> new NominalValuation(purchaseValue);
        };
    }

    public static Currency currency(Currency currency) {
        return currency != null ? currency : DEFAULT_CURRENCY;
    }

    private static PriceSource toPriceSource(ValuationFields fields) {
        return switch (require(fields.priceSource(), "priceSource")) {
            case INSTRUMENT -> new InstrumentPriceSource(new InstrumentCode(require(fields.instrumentCode(), "instrumentCode")));
            case LINK -> new LinkPriceSource(new PriceRefreshUrl(require(fields.priceRefreshUrl(), "priceRefreshUrl")));
            case MANUAL -> ManualPriceSource.instance();
        };
    }

    private static <T> T require(T value, String field) {
        if (value == null) {
            throw new DomainValidationException("investment.request.field-required",
                    "Field '" + field + "' is required for this investment type");
        }
        return value;
    }
}
