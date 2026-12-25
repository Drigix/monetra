import { SystemSettlementCategory } from "./enums/system-settlement-category.enum";

export interface SettlementCategory {
    id: string;
    code: SystemSettlementCategory | null;
    name: string;
    description: string | null;
    icon: string;
}

export interface SettlementCategoryOption extends SettlementCategory {
    label: string;
    color: string;
}

export interface CreateSettlementCategoryRequest {
    name: string;
    description?: string | null;
    icon: string;
}

export type UpdateSettlementCategoryRequest = CreateSettlementCategoryRequest;
