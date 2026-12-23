import { HttpClient, HttpParams } from "@angular/common/http";
import { inject, Injectable } from "@angular/core";
import { SERVER_URL } from "@config/url.const";
import { Currency } from "@entities/enums/currency.enum";
import { MonthlySettlementSummary, YearlySettlementSummary } from "@entities/group_query/settlement-summary.model";
import { Observable } from "rxjs";

@Injectable({ providedIn: 'root' })
export class SettlementSummaryService {
    private readonly http = inject(HttpClient);
    private readonly url = SERVER_URL + 'settlement/summary';

    getMonthly(year: number, currency = Currency.PLN): Observable<MonthlySettlementSummary[]> {
        const params = new HttpParams().set('year', year).set('currency', currency);
        return this.http.get<MonthlySettlementSummary[]>(`${this.url}/monthly`, { params });
    }

    getYearly(years: number[], currency = Currency.PLN): Observable<YearlySettlementSummary[]> {
        const params = new HttpParams().set('years', years.join(',')).set('currency', currency);
        return this.http.get<YearlySettlementSummary[]>(`${this.url}/yearly`, { params });
    }
}