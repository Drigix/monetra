import { CapitalizationPeriod } from './enums/capitalization-period.enum';
import { Currency } from './enums/currency.enum';
import { InvestmentType } from './enums/investment-type.enum';
import { PriceSourceKind } from './enums/price-source-kind.enum';
import { ValuationKind } from './enums/valuation-kind.enum';

/**
 * Investment of the current user valued on valuedAt (server: InvestmentResponse).
 * Fields of other valuation kinds are null. Dates use yyyy-MM-dd.
 */
export interface Investment {
  id: string;
  type: InvestmentType;
  valuationKind: ValuationKind;
  description: string;
  linkUrl: string | null;
  purchaseDate: string;
  currency: Currency;
  valuedAt: string;
  purchaseValue: number;
  currentValue: number;
  profit: number;
  profitPercent: number;
  sellable: boolean;
  // MARKET
  /** in priceCurrency */
  averagePurchasePrice: number | null;
  /** currency the asset is quoted in (e.g. USD for a US stock bought for PLN); null for other kinds */
  priceCurrency: Currency | null;
  priceSource: PriceSourceKind | null;
  instrumentCode: string | null;
  priceRefreshUrl: string | null;
  /** in priceCurrency */
  lastUnitPrice: number | null;
  lastQuotedAt: string | null;
  // INTEREST
  annualRate: number | null;
  capitalization: CapitalizationPeriod | null;
  maturityDate: string | null;
}

/** Valuation fields shared by create and update; which are required depends on the valuation kind. */
export interface InvestmentValuationFields {
  currency?: Currency;
  purchaseValue: number;
  averagePurchasePrice?: number | null;
  /** market only; the investment currency when not given; cannot be changed later */
  priceCurrency?: Currency | null;
  priceSource?: PriceSourceKind | null;
  instrumentCode?: string | null;
  priceRefreshUrl?: string | null;
  annualRate?: number | null;
  capitalization?: CapitalizationPeriod | null;
  maturityDate?: string | null;
}

export interface CreateInvestmentRequest extends InvestmentValuationFields {
  type: InvestmentType;
  description: string;
  linkUrl?: string | null;
  purchaseDate: string;
}

/** The type cannot change; currency, price currency, price source and instrument code must stay as stored. */
export interface UpdateInvestmentRequest extends InvestmentValuationFields {
  description: string;
  linkUrl?: string | null;
  purchaseDate: string;
}

/** Sells the whole investment. */
export interface SellInvestmentRequest {
  saleValue: number;
  saleDate: string;
  currency?: Currency;
}

export interface SetManualPriceRequest {
  unitPrice: number;
  currency?: Currency;
}

export interface RefreshLinkPricesRequest {
  ids: string[];
}

export interface RefreshLinkPricesResponse {
  refreshed: Investment[];
  failed: string[];
}
