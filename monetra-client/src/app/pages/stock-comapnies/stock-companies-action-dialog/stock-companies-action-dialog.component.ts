import { Component, inject, OnInit } from "@angular/core";
import { FormBuilder, FormControl, FormGroup, Validators } from "@angular/forms";
import { InstrumentMarket } from "@entities/enums/instrument-market.enum";
import { CreateInstrumentRequest, Instrument, UpdateInstrumentRequest } from "@entities/instrument.model";
import { ButtonClickType } from "@entities/types/button-click.types";
import { TranslateService } from "@ngx-translate/core";
import { MarketDataService } from "@services/market-data.service";
import { DynamicDialogConfig, DynamicDialogRef } from "primeng/dynamicdialog";
import { Observable, of, switchMap } from "rxjs";
import { CURRENCIES_LIST } from "src/app/models/constans/currencies-list.const";
import { INSTRUMENT_MARKETS_LIST } from "src/app/models/constans/instrument-markets-list.const";

@Component({
    selector: 'app-stock-companies-action-dialog',
    templateUrl: './stock-companies-action-dialog.component.html',
    styleUrls: ['./stock-companies-action-dialog.component.scss'],
    standalone: false
})
export class StockCompaniesActionDialogComponent implements OnInit {

    /** limits of the server icon endpoint */
    readonly iconAccept = 'image/png,image/jpeg,image/webp';
    readonly iconMaxFileSize = 256 * 1024;

    formGroup!: FormGroup;
    dialogType?: ButtonClickType;
    currencies = CURRENCIES_LIST;
    markets = INSTRUMENT_MARKETS_LIST.map(market => ({ ...market }));
    instrument?: Instrument;
    iconFile: File | null = null;
    iconPreview: string | null = null;
    iconRemoved = false;

    private readonly formBuilder = inject(FormBuilder);
    private readonly ref = inject(DynamicDialogRef);
    private readonly config = inject(DynamicDialogConfig);
    private readonly translationService = inject(TranslateService);
    private readonly marketDataService = inject(MarketDataService);

    ngOnInit(): void {
        this.initTranslations();
        this.createFormGroup();
        this.loadPageValues();
    }

    initTranslations(): void {
        this.markets.forEach(market => market.name = this.translationService.instant(market.name));
    }

    createFormGroup(): void {
        this.formGroup = this.formBuilder.group({
            market: new FormControl<InstrumentMarket | null>(null, [Validators.required]),
            code: new FormControl<string | null>(null, [Validators.required, Validators.maxLength(20)]),
            name: new FormControl<string | null>(null, [Validators.required, Validators.maxLength(100)]),
            price: new FormControl<number | null>(null, [Validators.required, Validators.min(0.00000001)]),
            currency: new FormControl(null, [Validators.required])
        });
    }

    loadPageValues(): void {
        this.dialogType = this.config.data.clickType;
        const instrument: Instrument = this.config.data.stockCompany;
        if (this.dialogType === 'edit' && instrument) {
            this.instrument = instrument;
            this.formGroup.patchValue({
                market: instrument.market,
                code: instrument.code,
                name: instrument.name,
                price: instrument.price,
                currency: instrument.currency
            });
            this.formGroup.get('code')?.disable();
        }
    }

    onMarketChange(market: InstrumentMarket): void {
        const currencyControl = this.formGroup.get('currency');
        if (!currencyControl?.value) {
            currencyControl?.setValue(this.markets.find(m => m.value === market)?.defaultCurrency ?? null);
        }
    }

    onIconFileChange(file: File): void {
        this.iconFile = file;
        this.iconRemoved = false;
    }

    onIconPreviewChange(preview: string | null): void {
        this.iconPreview = preview;
    }

    onRemoveIcon(): void {
        this.iconFile = null;
        this.iconPreview = null;
        this.iconRemoved = true;
    }

    get showCurrentIcon(): boolean {
        return !!this.instrument?.iconUrl && !this.iconFile && !this.iconRemoved;
    }

    get canRemoveIcon(): boolean {
        return !!this.iconFile || this.showCurrentIcon;
    }

    onCloseDialog(): void {
        this.ref.close();
    }

    onSave(): void {
        if (this.formGroup.invalid) {
            this.formGroup.markAllAsTouched();
            return;
        }
        const value = this.formGroup.getRawValue();
        let save$: Observable<Instrument>;
        if (this.dialogType === 'add') {
            const request: CreateInstrumentRequest = {
                market: value.market,
                code: value.code.trim(),
                name: value.name.trim(),
                price: value.price,
                currency: value.currency
            };
            save$ = this.marketDataService.createInstrument(request);
        } else if (this.dialogType === 'edit' && this.instrument) {
            const request: UpdateInstrumentRequest = {
                market: value.market,
                name: value.name.trim(),
                price: value.price,
                currency: value.currency
            };
            save$ = this.marketDataService.updateInstrument(this.instrument.id, request);
        } else {
            return;
        }
        save$.pipe(switchMap(saved => this.saveIcon(saved))).subscribe({
            next: () => {
                this.ref.close({ save: true });
            },
            error: (err) => {
                console.log(err);
            }
        });
    }

    private saveIcon(instrument: Instrument): Observable<Instrument> {
        if (this.iconFile) {
            return this.marketDataService.uploadIcon(instrument.id, this.iconFile);
        }
        if (this.iconRemoved && instrument.iconUrl) {
            return this.marketDataService.removeIcon(instrument.id);
        }
        return of(instrument);
    }
}
