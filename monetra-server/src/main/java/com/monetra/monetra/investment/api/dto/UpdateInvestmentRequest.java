package com.monetra.monetra.investment.api.dto;

import com.monetra.monetra.investment.domain.model.CapitalizationPeriod;
import com.monetra.monetra.investment.domain.model.InvestmentDescription;
import com.monetra.monetra.investment.domain.model.PriceRefreshUrl;
import com.monetra.monetra.investment.domain.model.PriceSourceKind;
import com.monetra.monetra.shared.domain.model.Currency;
import com.monetra.monetra.shared.domain.model.ExternalLink;
import com.monetra.monetra.shared.domain.model.InstrumentCode;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Edits an investment. The type cannot be changed, so it is not part of the request; the currency, the price currency,
 * the price source and the instrument code must stay the same as stored (the domain rejects a change).
 */
public record UpdateInvestmentRequest(
        @NotBlank @Size(min = InvestmentDescription.MIN_LENGTH, max = InvestmentDescription.MAX_LENGTH) String description,
        @Size(max = ExternalLink.MAX_LENGTH) String linkUrl,
        @NotNull LocalDate purchaseDate,
        Currency currency,
        @NotNull @Positive @Digits(integer = 17, fraction = 2) BigDecimal purchaseValue,
        @Positive @Digits(integer = 17, fraction = 8) BigDecimal averagePurchasePrice,
        Currency priceCurrency,
        PriceSourceKind priceSource,
        @Size(max = InstrumentCode.MAX_LENGTH) String instrumentCode,
        @Size(max = PriceRefreshUrl.MAX_LENGTH) String priceRefreshUrl,
        @DecimalMin("0") @DecimalMax("100") @Digits(integer = 3, fraction = 4) BigDecimal annualRate,
        CapitalizationPeriod capitalization,
        LocalDate maturityDate) implements ValuationFields {
}
