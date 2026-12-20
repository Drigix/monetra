import { Currency } from "@entities/enums/currency.enum";
import { InstrumentMarket } from "@entities/enums/instrument-market.enum";

/** Markets for the select; name is a translation key, defaultCurrency is suggested when the market is chosen. */
export const INSTRUMENT_MARKETS_LIST: { value: InstrumentMarket, name: string, defaultCurrency: Currency }[] = [
    { value: InstrumentMarket.GPW, name: 'stockCompanies.markets.GPW', defaultCurrency: Currency.PLN },
    { value: InstrumentMarket.DE, name: 'stockCompanies.markets.DE', defaultCurrency: Currency.EUR },
    { value: InstrumentMarket.US, name: 'stockCompanies.markets.US', defaultCurrency: Currency.USD },
    { value: InstrumentMarket.CRYPTO, name: 'stockCompanies.markets.CRYPTO', defaultCurrency: Currency.USD }
];
