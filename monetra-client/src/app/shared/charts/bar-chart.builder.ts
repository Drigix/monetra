import { ChartData, ChartDataset } from 'chart.js';
import { SeriesStyle } from './chart-palette';

export type BarLineData = ChartData<'bar' | 'line', number[], string>;
type BarLineDataset = ChartDataset<'bar' | 'line', number[]>;

export class BarChartBuilder {
    private labelsValue: string[] = [];
    private readonly datasets: BarLineDataset[] = [];

    static create(): BarChartBuilder {
        return new BarChartBuilder();
    }

    labels(labels: string[]): this {
        this.labelsValue = [...labels];
        return this;
    }

    bar(label: string, data: number[], style: SeriesStyle, options: Partial<ChartDataset<'bar', number[]>> = {}): this {
        this.datasets.push({
            type: 'bar', label, data: [...data],
            backgroundColor: style.color,
            borderColor: style.borderColor ?? style.color,
            borderRadius: 6,
            ...options,
        });
        return this;
    }

    line(label: string, data: number[], style: SeriesStyle, options: Partial<ChartDataset<'line', number[]>> = {}): this {
        this.datasets.push({
            type: 'line', label, data: [...data],
            borderColor: style.color,
            backgroundColor: style.color,
            tension: 0.3,
            pointRadius: 4,
            ...options,
        });
        return this;
    }

    build(): BarLineData {
        const mismatch = this.datasets.find(d => d.data.length !== this.labelsValue.length);
        if (mismatch) {
            throw new Error(`Dataset "${mismatch.label}" has ${mismatch.data.length} values for ${this.labelsValue.length} labels`);
        }
        return { labels: this.labelsValue, datasets: this.datasets };
    }
}