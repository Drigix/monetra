import { Currency } from './enums/currency.enum';
import { InvestmentType } from './enums/investment-type.enum';

export interface InvestmentSale {
  id: string;
  investmentId: string;
  type: InvestmentType;
  description: string;
  linkUrl: string | null;
  purchaseDate: string;
  saleDate: string;
  purchaseValue: number;
  saleValue: number;
  profit: number;
  currency: Currency;
}
