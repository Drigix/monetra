import { Component, EventEmitter, inject, Input, OnChanges, Output } from '@angular/core';
import { SettlementCategoryOption } from '@entities/settlement-category.model';
import { Settlement } from '@entities/settlement.model';
import { TranslateService } from '@ngx-translate/core';
import { MoneyUtil } from '@shared/utils/money.util';

/** Sum of the entries of one category. */
export interface CategoryShare {
    /** null for entries without a category */
    categoryId: string | null;
    label: string;
    icon: string;
    color: string;
    amount: number;
    /** share in the sum of all entries, 0-100 */
    percent: number;
    /** length of the bar, 0-100; the biggest category has 100 */
    barValue: number;
}

/**
 * Entries summed by category, from the biggest sum. Shows exactly the entries it gets, so the caller
 * chooses the type, the period and the currency (amounts in different currencies must not be mixed).
 */
@Component({
    selector: 'app-settlement-balance-category-list-view',
    templateUrl: 'settlement-balance-category-list-view.component.html',
    styleUrls: ['settlement-balance-category-list-view.component.scss'],
    standalone: false
})

export class SettlementBalanceCategoryListViewComponent implements OnChanges {

    @Input() settlements: Settlement[] = [];
    /** Categories by id. */
    @Input() categories: Map<string, SettlementCategoryOption> = new Map();
    /** Highlighted category; null means entries without a category, undefined means none. */
    @Input() selectedCategoryId?: string | null;

    @Output() categoryClick = new EventEmitter<CategoryShare>();

    shares: CategoryShare[] = [];

    private readonly translateService = inject(TranslateService);

    ngOnChanges(): void {
        this.shares = this.toShares();
    }

    formatAmount(share: CategoryShare): string {
        return MoneyUtil.format(share.amount);
    }

    formatPercent(share: CategoryShare): string {
        return share.percent < 1 ? '< 1%' : `${Math.round(share.percent)}%`;
    }

    private toShares(): CategoryShare[] {
        const amounts = new Map<string | null, number>();
        this.settlements.forEach(({ categoryId, amount }) =>
            amounts.set(categoryId ?? null, (amounts.get(categoryId ?? null) ?? 0) + amount));

        const sorted = [...amounts].filter(([, amount]) => amount > 0).sort(([, a], [, b]) => b - a);
        const total = sorted.reduce((sum, [, amount]) => sum + amount, 0);
        const biggest = sorted[0]?.[1] ?? 0;

        return sorted.map(([categoryId, amount]) => {
            const category = categoryId ? this.categories.get(categoryId) : undefined;
            return {
                categoryId,
                label: category?.label ?? this.translateService.instant('settlement.balanceChart.noCategory'),
                icon: category?.icon ?? 'pi-question-circle',
                color: category?.color ?? 'var(--p-surface-400)',
                amount,
                percent: amount / total * 100,
                barValue: amount / biggest * 100
            };
        });
    }
}
