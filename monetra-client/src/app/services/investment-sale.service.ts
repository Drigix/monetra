import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { SERVER_URL } from '@config/url.const';
import { InvestmentSale } from '@entities/investment-sale.model';
import { DateUtil } from '@shared/date/date.util';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class InvestmentSaleService {

  private resourceUrl = SERVER_URL + 'investment-sale';
  private readonly http = inject(HttpClient);

  getSales(from: Date, to: Date): Observable<InvestmentSale[]> {
    const params = new HttpParams()
      .set('from', DateUtil.simpleDateFormatter(from))
      .set('to', DateUtil.simpleDateFormatter(to));
    return this.http.get<InvestmentSale[]>(this.resourceUrl, { params });
  }

  getSalesOfYear(year: number): Observable<InvestmentSale[]> {
    return this.getSales(new Date(year, 0, 1), new Date(year, 11, 31));
  }
}
