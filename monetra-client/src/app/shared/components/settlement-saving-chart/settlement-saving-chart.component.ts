import { Component, Input, OnInit } from '@angular/core';
import { DoughnutData } from "@shared/charts/doughnut-chart.builder";

@Component({
    selector: 'app-settlement-saving-chart',
    templateUrl: './settlement-saving-chart.component.html',
    styleUrls: ['./settlement-saving-chart.component.scss'],
    standalone: false
})
export class SettlementSavingChartComponent implements OnInit {

  /** Doughnut data with translated labels, built by InvestmentChartMapper. */
  @Input() data: DoughnutData = { labels: [], datasets: [] };

  options: any;

  ngOnInit(): void {
      const documentStyle = getComputedStyle(document.documentElement);
      const textColor = documentStyle.getPropertyValue('--uwb-text-subtle');


      this.options = {
          cutout: '60%',
          plugins: {
              legend: {
                  labels: {
                      color: textColor
                  }
              }
          }
      };
  }
}
