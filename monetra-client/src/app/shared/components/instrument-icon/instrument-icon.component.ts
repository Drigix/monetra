import { Component, inject, Input, OnChanges, OnDestroy, SimpleChanges } from '@angular/core';
import { MarketDataService } from '@services/market-data.service';
import { Subscription } from 'rxjs';

/**
 * Logo of an instrument. The icon endpoint needs the Authorization header, so the image is loaded through
 * HttpClient and shown from an object URL. Without an icon (or when it cannot be loaded) a placeholder is shown.
 */
@Component({
    selector: 'app-instrument-icon',
    template: `
        @if (src) {
            <img [src]="src" [alt]="alt" [style.width.px]="size" [style.height.px]="size" [class]="styleClass" class="instrument-icon" />
        } @else {
            <span class="instrument-icon-placeholder" [class]="styleClass" [style.width.px]="size" [style.height.px]="size" [style.font-size.px]="size / 2">
                <i class="pi pi-building-columns"></i>
            </span>
        }
    `,
    styleUrls: ['./instrument-icon.component.scss'],
    standalone: false
})
export class InstrumentIconComponent implements OnChanges, OnDestroy {

    @Input() iconUrl?: string | null = null;
    @Input() alt = 'logo';
    @Input() size = 40;
    @Input() styleClass = '';

    src: string | null = null;
    private subscription?: Subscription;
    private marketDataService = inject(MarketDataService);

    ngOnChanges(changes: SimpleChanges): void {
        if (changes['iconUrl']) {
            this.load();
        }
    }

    ngOnDestroy(): void {
        this.clear();
    }

    private load(): void {
        this.clear();
        if (!this.iconUrl) {
            return;
        }
        this.subscription = this.marketDataService.getIcon(this.iconUrl).subscribe({
            next: (blob) => this.src = URL.createObjectURL(blob),
            error: () => this.src = null
        });
    }

    private clear(): void {
        this.subscription?.unsubscribe();
        if (this.src) {
            URL.revokeObjectURL(this.src);
        }
        this.src = null;
    }
}
