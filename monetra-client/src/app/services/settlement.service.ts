import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { SERVER_URL } from '@config/url.const';
import { UpdateScope } from '@entities/enums/update-scope.enum';
import { CreateSettlementRequest, Settlement, UpdateSettlementRequest } from '@entities/settlement.model';
import { DateUtil } from '@shared/date/date.util';
import { Observable } from 'rxjs';

@Injectable({providedIn: 'root'})
export class SettlementsService {

  private resourceUrl = SERVER_URL + 'settlement';

  constructor(private http: HttpClient) { }

  /** Creates one entry per month of the range; returns them in ascending month order. */
  createSettlement(request: CreateSettlementRequest): Observable<Settlement[]> {
    return this.http.post<Settlement[]>(this.resourceUrl, request);
  }

  /** Returns the selected entry after the change. */
  updateSettlement(id: string, request: UpdateSettlementRequest): Observable<Settlement> {
    return this.http.put<Settlement>(`${this.resourceUrl}/${id}`, request);
  }

  /** Deletes one entry, or with SERIES scope every entry of its series. */
  deleteSettlement(id: string, scope: UpdateScope = UpdateScope.SINGLE): Observable<void> {
    const params = new HttpParams().set('scope', scope);
    return this.http.delete<void>(`${this.resourceUrl}/${id}`, { params });
  }

  /** Entries in the months from fromDate to toDate (both inclusive). */
  getSettlementsBetweenDates(fromDate: Date, toDate: Date): Observable<Settlement[]> {
    return this.http.get<Settlement[]>(
      `${this.resourceUrl}/${DateUtil.toYearMonth(fromDate)}/${DateUtil.toYearMonth(toDate)}`);
  }

  /** Entries whose description contains the text, ignoring case. */
  searchSettlements(text: string): Observable<Settlement[]> {
    return this.http.get<Settlement[]>(`${this.resourceUrl}/${encodeURIComponent(text)}`);
  }

  // TODO: the endpoints below do not exist in the new API yet (charts will be migrated later)

  getSummarizeSettlementsBetweenDates(fromDate:string, toDate:string): Observable<any> {
    return this.http.get<any>(`${this.resourceUrl}/summarize/${fromDate}/${toDate}`);
  }

  getSummarizeYearChartDataset(year: number): Observable<any> {
    return this.http.get<any>(`${this.resourceUrl}/chart/${year}`);
  }

  getSummarizeYearsChartDataset(years: number[]): Observable<any> {
    const params = new HttpParams().set('years', years.sort((a, b) => a - b).join('^'));
    return this.http.get<any>(`${this.resourceUrl}/compareYears/chart`, { params: params });
  }
}
