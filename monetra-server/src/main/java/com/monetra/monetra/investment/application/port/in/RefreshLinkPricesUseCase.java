package com.monetra.monetra.investment.application.port.in;

import com.monetra.monetra.investment.application.query.InvestmentView;
import com.monetra.monetra.investment.domain.model.InvestmentId;
import com.monetra.monetra.shared.domain.model.UserId;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public interface RefreshLinkPricesUseCase {

    /**
     * Reads the current price from the link of each given investment of the user (the old gold and silver refresh).
     * A failing link does not stop the others; investments of other users or without a price link are skipped.
     */
    Result refreshLinkPrices(UserId ownerId, Collection<InvestmentId> investmentIds);

    /**
     * @param refreshed investments with a new price
     * @param failed    ids whose link did not return a price
     */
    record Result(List<InvestmentView> refreshed, List<UUID> failed) {

        public Result {
            refreshed = List.copyOf(Objects.requireNonNull(refreshed, "refreshed"));
            failed = List.copyOf(Objects.requireNonNull(failed, "failed"));
        }
    }
}
