import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { SERVER_URL } from '@config/url.const';
import {
  CreateInvestmentRequest,
  Investment,
  RefreshLinkPricesRequest,
  RefreshLinkPricesResponse,
  SellInvestmentRequest,
  SetManualPriceRequest,
  UpdateInvestmentRequest
} from '@entities/investment.model';
import { InvestmentSale } from '@entities/investment-sale.model';
import { DateUtil } from '@shared/date/date.util';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class InvestmentService {

  private resourceUrl = SERVER_URL + 'investment';
  private readonly http = inject(HttpClient);

  getActiveInvestments(date?: Date): Observable<Investment[]> {
    const params = date ? new HttpParams().set('date', DateUtil.simpleDateFormatter(date)) : undefined;
    return this.http.get<Investment[]>(this.resourceUrl, { params });
  }

  getInvestment(id: string): Observable<Investment> {
    return this.http.get<Investment>(`${this.resourceUrl}/${id}`);
  }

  createInvestment(request: CreateInvestmentRequest): Observable<Investment> {
    return this.http.post<Investment>(this.resourceUrl, request);
  }

  updateInvestment(id: string, request: UpdateInvestmentRequest): Observable<Investment> {
    return this.http.put<Investment>(`${this.resourceUrl}/${id}`, request);
  }

  deleteInvestment(id: string): Observable<void> {
    return this.http.delete<void>(`${this.resourceUrl}/${id}`);
  }

  sellInvestment(id: string, request: SellInvestmentRequest): Observable<InvestmentSale> {
    return this.http.post<InvestmentSale>(`${this.resourceUrl}/${id}/sale`, request);
  }

  setManualPrice(id: string, request: SetManualPriceRequest): Observable<Investment> {
    return this.http.put<Investment>(`${this.resourceUrl}/${id}/price`, request);
  }

  refreshLinkPrices(ids: string[]): Observable<RefreshLinkPricesResponse> {
    const request: RefreshLinkPricesRequest = { ids };
    return this.http.post<RefreshLinkPricesResponse>(`${this.resourceUrl}/refresh-prices`, request);
  }
}
