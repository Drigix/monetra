package com.monetra.monetra.investment.domain.model;

/**
 * Where the latest unit price of a market-valued investment comes from.
 */
public sealed interface PriceSource permits InstrumentPriceSource, LinkPriceSource, ManualPriceSource {

    PriceSourceKind kind();
}
