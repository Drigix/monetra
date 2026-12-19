package com.monetra.monetra.marketdata.api.dto;

import java.util.List;

/**
 * @param refreshed instruments with a new price
 * @param failed    ids of instruments for which no provider returned a usable price
 */
public record RefreshInstrumentPricesResponse(List<InstrumentResponse> refreshed, List<String> failed) {
}
