package com.monetra.monetra.investment.application.query;

import com.monetra.monetra.investment.domain.model.InvestmentSale;
import com.monetra.monetra.investment.domain.model.InvestmentType;
import com.monetra.monetra.shared.domain.model.Currency;
import com.monetra.monetra.shared.domain.model.ExternalLink;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Read model of a sold investment.
 *
 * @param link {@code null} when not set
 */
public record InvestmentSaleView(UUID id,
                                 UUID investmentId,
                                 InvestmentType type,
                                 String description,
                                 String link,
                                 LocalDate purchaseDate,
                                 LocalDate saleDate,
                                 BigDecimal purchaseValue,
                                 BigDecimal saleValue,
                                 BigDecimal profit,
                                 Currency currency) {

    public static InvestmentSaleView from(InvestmentSale sale) {
        return new InvestmentSaleView(
                sale.id().value(),
                sale.investmentId().value(),
                sale.type(),
                sale.description().value(),
                sale.link().map(ExternalLink::value).orElse(null),
                sale.purchaseDate(),
                sale.saleDate(),
                sale.purchaseValue().amount(),
                sale.saleValue().amount(),
                sale.profit().amount(),
                sale.saleValue().currency());
    }
}
