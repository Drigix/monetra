import { HttpClient, HttpParams } from "@angular/common/http";
import { inject, Injectable } from "@angular/core";
import { SERVER_URL } from "@config/url.const";
import { Currency } from "@entities/enums/currency.enum";
import { InvestmentType } from "@entities/enums/investment-type.enum";
import {
    InterestInvestmentMonthly,
    InvestmentTypeSummary,
    MarketPositionSummary,
    MonthlyInvestmentSaleSummary
} from "@entities/group_query/investment-summary.model";
import { Observable } from "rxjs";

/** Grouped values of investments and sales for the charts (server: /api/investment-summary). */
@Injectable({ providedIn: 'root' })
export class InvestmentSummaryService {

    private readonly http = inject(HttpClient);
    private readonly url = SERVER_URL + 'investment-summary';

    /** Purchase and current value per type of the investments active today. */
    getByType(currency = Currency.PLN): Observable<InvestmentTypeSummary[]> {
        const params = new HttpParams().set('currency', currency);
        return this.http.get<InvestmentTypeSummary[]>(`${this.url}/by-type`, { params });
    }

    /** Market investments active today grouped into positions, largest purchase value first. */
    getMarketPositions(currency = Currency.PLN): Observable<MarketPositionSummary[]> {
        const params = new HttpParams().set('currency', currency);
        return this.http.get<MarketPositionSummary[]>(`${this.url}/market-positions`, { params });
    }

    /** Value of each bond and deposit active in the year at the end of every month. */
    getInterestMonthly(year: number, currency = Currency.PLN): Observable<InterestInvestmentMonthly[]> {
        const params = new HttpParams().set('year', year).set('currency', currency);
        return this.http.get<InterestInvestmentMonthly[]>(`${this.url}/interest/monthly`, { params });
    }

    /** Sales of every month of the year (12 entries); all types when no type is given. */
    getSalesMonthly(year: number, type?: InvestmentType, currency = Currency.PLN): Observable<MonthlyInvestmentSaleSummary[]> {
        let params = new HttpParams().set('year', year).set('currency', currency);
        if (type) {
            params = params.set('type', type);
        }
        return this.http.get<MonthlyInvestmentSaleSummary[]>(`${this.url}/sales/monthly`, { params });
    }
}
