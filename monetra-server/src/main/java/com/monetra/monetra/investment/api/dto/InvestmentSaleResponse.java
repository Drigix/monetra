package com.monetra.monetra.investment.api.dto;

import com.monetra.monetra.investment.domain.model.InvestmentType;
import com.monetra.monetra.shared.domain.model.Currency;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * A sold investment with its realized result.
 */
public record InvestmentSaleResponse(String id,
                                     String investmentId,
                                     InvestmentType type,
                                     String description,
                                     String linkUrl,
                                     LocalDate purchaseDate,
                                     LocalDate saleDate,
                                     BigDecimal purchaseValue,
                                     BigDecimal saleValue,
                                     BigDecimal profit,
                                     Currency currency) {
}
