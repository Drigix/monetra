import { Component, EventEmitter, Input, OnInit, Output, signal } from '@angular/core';
import { Instrument } from '@entities/instrument.model';
import { ButtonClickType } from '@entities/types/button-click.types';

@Component({
    selector: 'app-custom-stock-company-data-view',
    templateUrl: 'custom-stock-company-data-view.component.html',
    styleUrls: ['custom-stock-company-data-view.component.scss'],
    standalone: false
})

export class CustomStockCompanyDataViewComponent implements OnInit {

    @Input()
    set stockCompanies(companies: Instrument[]) {
        this._stockCompanies = companies;
        this.loading.set(false);
    }

    get stockCompanies(): Instrument[] {
        return this._stockCompanies;
    }

    @Output() emitButtonClick: EventEmitter<{ clickType: ButtonClickType, stockCompany?: Instrument }> = new EventEmitter<{ clickType: ButtonClickType, stockCompany?: Instrument }>();

    loading = signal<boolean>(false);

    private _stockCompanies: Instrument[] = [];

    ngOnInit() { }

    onButtonClick(clickType: ButtonClickType, stockCompany?: Instrument): void {
        if (clickType === 'refresh') {
            this.loading.set(true);
        }
        this.emitButtonClick.emit({ clickType, stockCompany });
    }
}
