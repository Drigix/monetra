package com.monetra.monetra.investment.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.math.BigDecimal;

/**
 * Investment valuation settings from {@code monetra.investment.valuation}.
 *
 * @param foreignPriceAdjustmentPercent fixed correction in percent (e.g. {@code 10}) of market investments
 *                                      quoted in another currency than the investment currency
 */
@ConfigurationProperties("monetra.investment.valuation")
public record InvestmentValuationProperties(@DefaultValue("0") BigDecimal foreignPriceAdjustmentPercent) {
}
