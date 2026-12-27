import { Component, Input, OnInit } from '@angular/core';
import { BarLineData } from '@shared/charts/bar-chart.builder';
import { MoneyUtil } from '@shared/utils/money.util';

@Component({
    selector: 'app-profit-line-chart',
    templateUrl: './profit-line-chart.component.html',
    styleUrls: ['./profit-line-chart.component.scss'],
    standalone: false
})
export class ProfitLineChartComponent implements OnInit {

    /** Lines with translated labels, built by InvestmentChartMapper. */
    @Input() data: BarLineData = { labels: [], datasets: [] };
    @Input() purchaseTotal = 0;
    @Input() currentTotal = 0;

    options: any;

    ngOnInit(): void {
        const documentStyle = getComputedStyle(document.documentElement);
        const textColor = documentStyle.getPropertyValue('--uwb-text-subtle');
        const textColorSecondary = documentStyle.getPropertyValue('--text-color-secondary');
        const surfaceBorder = documentStyle.getPropertyValue('--surface-border');

        this.options = {
            maintainAspectRatio: false,
            aspectRatio: 0.6,
            plugins: {
                legend: {
                    labels: {
                        color: textColor
                    }
                }
            },
            scales: {
                x: {
                    ticks: {
                        color: textColorSecondary
                    },
                    grid: {
                        color: surfaceBorder,
                        drawBorder: false
                    }
                },
                y: {
                    ticks: {
                        color: textColorSecondary
                    },
                    grid: {
                        color: surfaceBorder,
                        drawBorder: false
                    }
                }
            }
        };
    }

    formatAmount(value: number): string {
        return MoneyUtil.format(value);
    }
}
