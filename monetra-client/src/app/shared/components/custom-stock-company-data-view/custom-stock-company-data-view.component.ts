import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { Instrument } from '@entities/instrument.model';
import { ButtonClickType } from '@entities/types/button-click.types';

@Component({
    selector: 'app-custom-stock-company-data-view',
    templateUrl: 'custom-stock-company-data-view.component.html',
    styleUrls: ['custom-stock-company-data-view.component.scss'],
    standalone: false
})

export class CustomStockCompanyDataViewComponent implements OnInit {

    @Input() stockCompanies: Instrument[] = [];
    @Output() emitButtonClick: EventEmitter<{ clickType: ButtonClickType, stockCompany?: Instrument }> = new EventEmitter<{ clickType: ButtonClickType, stockCompany?: Instrument }>();

    ngOnInit() { }

    onButtonClick(clickType: ButtonClickType, stockCompany?: Instrument): void {
        this.emitButtonClick.emit({ clickType, stockCompany });
    }
}
