import { CapitalizationPeriod } from "@entities/enums/capitalization-period.enum";
import { InstrumentType } from "@entities/enums/instrument-type.enum";
import { InvestmentType } from "@entities/enums/investment-type.enum";
import { PriceSourceKind } from "@entities/enums/price-source-kind.enum";
import { ValuationKind } from "@entities/enums/valuation-kind.enum";
import { DropdownItem } from "../dropdown-item.model";

/** What the server allows for an investment type (mirror of the server InvestmentType). */
export interface InvestmentTypeRule {
  valuationKind: ValuationKind;
  /** price sources allowed for MARKET types, empty for the others */
  priceSources: PriceSourceKind[];
  /** instrument type offered for the INSTRUMENT price source, null for all instruments */
  instrumentType: InstrumentType | null;
}

export const INVESTMENT_TYPE_RULES: Record<InvestmentType, InvestmentTypeRule> = {
  [InvestmentType.STOCK]: {
    valuationKind: ValuationKind.MARKET,
    priceSources: [PriceSourceKind.INSTRUMENT, PriceSourceKind.MANUAL],
    instrumentType: InstrumentType.STOCK
  },
  [InvestmentType.CRYPTO]: {
    valuationKind: ValuationKind.MARKET,
    priceSources: [PriceSourceKind.INSTRUMENT, PriceSourceKind.MANUAL],
    instrumentType: InstrumentType.CRYPTO
  },
  [InvestmentType.GOLD]: {
    valuationKind: ValuationKind.MARKET,
    priceSources: [PriceSourceKind.INSTRUMENT, PriceSourceKind.LINK, PriceSourceKind.MANUAL],
    instrumentType: null
  },
  [InvestmentType.SILVER]: {
    valuationKind: ValuationKind.MARKET,
    priceSources: [PriceSourceKind.INSTRUMENT, PriceSourceKind.LINK, PriceSourceKind.MANUAL],
    instrumentType: null
  },
  [InvestmentType.BONDS]: { valuationKind: ValuationKind.INTEREST, priceSources: [], instrumentType: null },
  [InvestmentType.DEPOSIT]: { valuationKind: ValuationKind.INTEREST, priceSources: [], instrumentType: null },
  [InvestmentType.NONE]: { valuationKind: ValuationKind.NOMINAL, priceSources: [], instrumentType: null }
};

/** Translation key of an investment type (existing keys settlement.savingTypes.*). */
export function investmentTypeLabelKey(type: InvestmentType): string {
  return `settlement.savingTypes.${type.toLowerCase()}`;
}

/** Investment types for a dropdown; names are translation keys. */
export function investmentTypeList(): DropdownItem[] {
  return Object.values(InvestmentType).map(type => new DropdownItem(investmentTypeLabelKey(type), type));
}

/** Price sources for a dropdown; names are translation keys. */
export function priceSourceList(sources: PriceSourceKind[] = Object.values(PriceSourceKind)): DropdownItem[] {
  return sources.map(source => new DropdownItem(`investment.priceSources.${source}`, source));
}

/** Capitalization periods for a dropdown; names are translation keys. */
export function capitalizationList(): DropdownItem[] {
  return Object.values(CapitalizationPeriod)
    .map(period => new DropdownItem(`investment.capitalizations.${period}`, period));
}
