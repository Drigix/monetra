package com.monetra.monetra.marketdata.application.port.in;

import com.monetra.monetra.marketdata.application.query.InstrumentView;
import com.monetra.monetra.marketdata.domain.model.InstrumentId;
import com.monetra.monetra.shared.domain.model.UserId;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public interface RefreshInstrumentPricesUseCase {

    /**
     * Fetches the current price of each given instrument of the user from the market data providers
     * (the refresh button: one instrument or several). A failing instrument does not stop the others;
     * instruments of other users are skipped.
     */
    Result refresh(UserId ownerId, Collection<InstrumentId> ids);

    /**
     * @param refreshed instruments with a new price
     * @param failed    ids for which no provider returned a usable price
     */
    record Result(List<InstrumentView> refreshed, List<UUID> failed) {

        public Result {
            refreshed = List.copyOf(Objects.requireNonNull(refreshed, "refreshed"));
            failed = List.copyOf(Objects.requireNonNull(failed, "failed"));
        }
    }
}
