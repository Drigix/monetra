import { ChartData, ChartDataset } from "chart.js";

export type DoughnutData = ChartData<'doughnut', number[], string>;
type DoughnutDataset = ChartDataset<'doughnut', number[]>;

/** Builds the data of a doughnut chart, the same way as BarChartBuilder: labels first, then the datasets. */
export class DoughnutChartBuilder {
    private labelsValue: string[] = [];
    private readonly datasets: DoughnutDataset[] = [];

    static create(): DoughnutChartBuilder {
        return new DoughnutChartBuilder();
    }

    labels(labels: string[]): this {
        this.labelsValue = [...labels];
        return this;
    }

    /** One ring of the doughnut: a value and a color for every label. */
    dataset(label: string, data: number[], colors: string[], options: Partial<DoughnutDataset> = {}): this {
        this.datasets.push({
            label, data: [...data],
            backgroundColor: [...colors],
            hoverBackgroundColor: [...colors],
            ...options,
        });
        return this;
    }

    build(): DoughnutData {
        const mismatch = this.datasets.find(d => d.data.length !== this.labelsValue.length);
        if (mismatch) {
            throw new Error(`Dataset "${mismatch.label}" has ${mismatch.data.length} values for ${this.labelsValue.length} labels`);
        }
        return { labels: this.labelsValue, datasets: this.datasets };
    }
}
