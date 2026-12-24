package com.monetra.monetra.investment.api.dto;

import com.monetra.monetra.investment.domain.model.CapitalizationPeriod;
import com.monetra.monetra.investment.domain.model.PriceSourceKind;
import com.monetra.monetra.shared.domain.model.Currency;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Valuation fields shared by the create and update requests. Which of them are required depends on the
 * valuation kind of the investment type; fields of other kinds are ignored.
 */
public interface ValuationFields {

    /** Optional, PLN when not given. */
    Currency currency();

    /** Purchase value (market), principal (bonds, deposits) or cash amount (no investment). */
    BigDecimal purchaseValue();

    /** Market only, in {@link #priceCurrency()}. */
    BigDecimal averagePurchasePrice();

    /**
     * Market only, optional: the currency the asset is quoted in (e.g. USD for a US stock bought for PLN).
     * The investment currency when not given. Cannot be changed later.
     */
    Currency priceCurrency();

    /** Market only. */
    PriceSourceKind priceSource();

    /** Market with {@link PriceSourceKind#INSTRUMENT} only. */
    String instrumentCode();

    /** Market with {@link PriceSourceKind#LINK} only. */
    String priceRefreshUrl();

    /** Bonds and deposits only, yearly rate in percent. */
    BigDecimal annualRate();

    /** Bonds and deposits only. */
    CapitalizationPeriod capitalization();

    /** Bonds and deposits only. */
    LocalDate maturityDate();
}
