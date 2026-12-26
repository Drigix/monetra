import { Currency } from './enums/currency.enum';
import { SettlementOrigin } from './enums/settlement-origin.enum';
import { SettlementType } from './enums/settlement-type.enum';
import { UpdateScope } from './enums/update-scope.enum';

export interface Settlement {
  id: string;
  /** null for a single-month entry */
  seriesId: string | null;
  categoryId: string | null;
  type: SettlementType;
  /** month of the entry, format yyyy-MM */
  period: string;
  description: string;
  linkUrl: string | null;
  amount: number;
  currency: Currency;
  origin: SettlementOrigin;
  editable: boolean;
}

export interface CreateSettlementRequest {
  type: SettlementType;
  categoryId?: string | null;
  dateFrom: string;
  dateTo: string;
  description: string;
  linkUrl?: string | null;
  amount: number;
  /** PLN when not given */
  currency?: Currency;
}

export interface UpdateSettlementRequest {
  /** SINGLE when not given */
  scope?: UpdateScope;
  dateFrom: string;
  dateTo?: string;
  description: string;
  linkUrl?: string | null;
  amount: number;
  /** PLN when not given */
  currency?: Currency;
  categoryId?: string | null;
}
