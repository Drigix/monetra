import { DateUtil } from "@shared/date/date.util";

export function monthLabel(period: string, locale = 'pl-PL'): string {
    return DateUtil.fromYearMonth(period).toLocaleString(locale, { month: 'short' });
}