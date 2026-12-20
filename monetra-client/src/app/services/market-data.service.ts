import { HttpClient, HttpParams } from "@angular/common/http";
import { Injectable } from "@angular/core";
import { SERVER_URL } from "@config/url.const";
import { InstrumentType } from "@entities/enums/instrument-type.enum";
import {
    CreateInstrumentRequest,
    Instrument,
    RefreshInstrumentPricesResponse,
    UpdateInstrumentRequest
} from "@entities/instrument.model";
import { Observable } from "rxjs";

@Injectable({ providedIn: 'root' })
export class MarketDataService {

    private resourceUrl = SERVER_URL + 'instrument';

    constructor(private http: HttpClient) { }

    getInstruments(type?: InstrumentType): Observable<Instrument[]> {
        const params = type ? new HttpParams().set('type', type) : undefined;
        return this.http.get<Instrument[]>(this.resourceUrl, { params });
    }

    getInstrument(id: string): Observable<Instrument> {
        return this.http.get<Instrument>(`${this.resourceUrl}/${id}`);
    }

    createInstrument(request: CreateInstrumentRequest): Observable<Instrument> {
        return this.http.post<Instrument>(this.resourceUrl, request);
    }

    updateInstrument(id: string, request: UpdateInstrumentRequest): Observable<Instrument> {
        return this.http.put<Instrument>(`${this.resourceUrl}/${id}`, request);
    }

    deleteInstrument(id: string): Observable<void> {
        return this.http.delete<void>(`${this.resourceUrl}/${id}`);
    }

    refreshPrices(ids: string[]): Observable<RefreshInstrumentPricesResponse> {
        return this.http.post<RefreshInstrumentPricesResponse>(`${this.resourceUrl}/refresh-prices`, { ids });
    }

    uploadIcon(id: string, file: File): Observable<Instrument> {
        const formData = new FormData();
        formData.append('file', file);
        return this.http.put<Instrument>(`${this.resourceUrl}/${id}/icon`, formData);
    }

    removeIcon(id: string): Observable<Instrument> {
        return this.http.delete<Instrument>(`${this.resourceUrl}/${id}/icon`);
    }

    /**
     * Loads the icon through HttpClient, so that the Authorization header is sent (a plain img src would not send it).
     * @param iconUrl iconUrl of the instrument, e.g. /api/instrument/{id}/icon?v=...
     */
    getIcon(iconUrl: string): Observable<Blob> {
        return this.http.get(this.resolveIconUrl(iconUrl), { responseType: 'blob' });
    }

    private resolveIconUrl(iconUrl: string): string {
        if (/^https?:\/\//.test(iconUrl)) {
            return iconUrl;
        }
        return SERVER_URL + iconUrl.replace(/^\/?(api\/)?/, '');
    }
}
