import { Currency } from './enums/currency.enum';
import { InstrumentMarket } from './enums/instrument-market.enum';
import { InstrumentType } from './enums/instrument-type.enum';
import { PriceOrigin } from './enums/price-origin.enum';

/** Stock or cryptocurrency of the current user (server: InstrumentResponse). */
export interface Instrument {
  id: string;
  market: InstrumentMarket;
  type: InstrumentType;
  code: string;
  name: string;
  price: number;
  currency: Currency;
  quotedAt: string;
  priceOrigin: PriceOrigin;
  iconUrl: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface CreateInstrumentRequest {
  market: InstrumentMarket;
  code: string;
  name: string;
  price: number;
  currency: Currency;
}

/** Everything except the code, which never changes. A changed price or currency is a manual price update. */
export interface UpdateInstrumentRequest {
  market: InstrumentMarket;
  name: string;
  price: number;
  currency: Currency;
}

export interface RefreshInstrumentPricesRequest {
  ids: string[];
}

export interface RefreshInstrumentPricesResponse {
  refreshed: Instrument[];
  failed: string[];
}
