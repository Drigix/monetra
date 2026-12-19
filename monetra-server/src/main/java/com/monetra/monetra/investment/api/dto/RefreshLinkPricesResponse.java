package com.monetra.monetra.investment.api.dto;

import java.util.List;

/**
 * @param refreshed investments with a new price
 * @param failed    ids of investments whose link returned no price
 */
public record RefreshLinkPricesResponse(List<InvestmentResponse> refreshed, List<String> failed) {
}
