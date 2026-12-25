import { SystemSettlementCategory } from "@entities/enums/system-settlement-category.enum";
import { SettlementCategory, SettlementCategoryOption } from "@entities/settlement-category.model";
import { TranslateService } from "@ngx-translate/core";

/** Colors come from the PrimeNG theme palette. */
const SYSTEM_CATEGORY_COLORS: Record<SystemSettlementCategory, string> = {
    [SystemSettlementCategory.MARKET]: 'var(--p-emerald-500)',
    [SystemSettlementCategory.JOB_SALARY]: 'var(--p-green-500)',
    [SystemSettlementCategory.GROCERIES]: 'var(--p-orange-500)',
    [SystemSettlementCategory.EATING_OUT]: 'var(--p-amber-500)',
    [SystemSettlementCategory.ELECTRONICS]: 'var(--p-blue-500)',
    [SystemSettlementCategory.SUBSCRIPTION]: 'var(--p-violet-500)',
    [SystemSettlementCategory.TAX]: 'var(--p-red-500)',
    [SystemSettlementCategory.HYGIENE]: 'var(--p-pink-500)',
    [SystemSettlementCategory.CLOTHES]: 'var(--p-fuchsia-500)',
    [SystemSettlementCategory.SPORT]: 'var(--p-yellow-500)',
    [SystemSettlementCategory.LOAN]: 'var(--p-indigo-500)',
    [SystemSettlementCategory.SUPPLEMENTS]: 'var(--p-lime-500)',
    [SystemSettlementCategory.HEALTH]: 'var(--p-rose-500)',
    [SystemSettlementCategory.ENTERTAINMENT]: 'var(--p-purple-500)',
    [SystemSettlementCategory.TRANSPORT]: 'var(--p-cyan-500)',
    [SystemSettlementCategory.OTHER]: 'var(--p-slate-500)'
};

const USER_CATEGORY_COLORS = Object.values(SYSTEM_CATEGORY_COLORS);

export class SettlementCategoryUtil {

    /** Categories with translated names and colors, in alphabetical order of the shown names. */
    static toOptions(categories: SettlementCategory[], translateService: TranslateService): SettlementCategoryOption[] {
        return categories
            .map(category => ({
                ...category,
                label: SettlementCategoryUtil.label(category, translateService),
                color: SettlementCategoryUtil.color(category)
            }))
            .sort((a, b) => a.label.localeCompare(b.label, 'pl'));
    }

    /** Translated name of a system category; the name as entered for a category of the user. */
    static label(category: SettlementCategory, translateService: TranslateService): string {
        if (!category.code) {
            return category.name;
        }
        const key = `settlement.categories.${category.code}`;
        const translation = translateService.instant(key);
        // a code added on the server but not translated yet
        return translation === key ? category.name : translation;
    }

    /** Fixed color of a system category; a category of the user gets one by its id, so it never changes. */
    static color(category: SettlementCategory): string {
        const systemColor = category.code ? SYSTEM_CATEGORY_COLORS[category.code] : undefined;
        return systemColor ?? USER_CATEGORY_COLORS[SettlementCategoryUtil.hash(category.id) % USER_CATEGORY_COLORS.length];
    }

    private static hash(text: string): number {
        return Array.from(text).reduce((hash, char) => (hash * 31 + char.charCodeAt(0)) >>> 0, 0);
    }
}
