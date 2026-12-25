import { HttpClient } from "@angular/common/http";
import { inject, Injectable } from "@angular/core";
import { SERVER_URL } from "@config/url.const";
import {
    CreateSettlementCategoryRequest,
    SettlementCategory,
    UpdateSettlementCategoryRequest
} from "@entities/settlement-category.model";
import { Observable } from "rxjs";

@Injectable({ providedIn: 'root' })
export class SettlementCategoriesService {

    private resourceUrl = SERVER_URL + 'settlement-category';
    private readonly http = inject(HttpClient);

    getAllSettlementCategories(): Observable<SettlementCategory[]> {
        return this.http.get<SettlementCategory[]>(this.resourceUrl);
    }

    createSettlementCategory(request: CreateSettlementCategoryRequest): Observable<SettlementCategory> {
        return this.http.post<SettlementCategory>(this.resourceUrl, request);
    }

    updateSettlementCategory(id: string, request: UpdateSettlementCategoryRequest): Observable<SettlementCategory> {
        return this.http.put<SettlementCategory>(`${this.resourceUrl}/${id}`, request);
    }

    deleteSettlementCategory(id: string): Observable<void> {
        return this.http.delete<void>(`${this.resourceUrl}/${id}`);
    }
}