import { Component, EventEmitter, Input, Output } from '@angular/core';
import { FileUploadHandlerEvent, FileUploadModule } from 'primeng/fileupload';
import { ButtonModule } from 'primeng/button';

@Component({
    selector: 'app-file-upload',
    template: `
        <div class="file-upload">
            <p-fileupload mode="basic" [customUpload]="true" [auto]="true" [accept]="accept" [maxFileSize]="maxFileSize" (uploadHandler)="onFileSelect($event)" [chooseLabel]="chooseLabel! | translate" [chooseIcon]="chooseIcon"
                invalidFileSizeMessageSummary="" [invalidFileSizeMessageDetail]="'fileUpload.invalidSize' | translate"
                invalidFileTypeMessageSummary="" [invalidFileTypeMessageDetail]="'fileUpload.invalidType' | translate"
                [chooseButtonProps]="{ severity: 'secondary', variant: 'outlined' }" />
            @if (showPreview && imageSrc) {
                <img [src]="imageSrc" alt="Image" class="shadow-md rounded-xl w-full sm:w-64" />
            }
        </div>
    `,
    styleUrls: ['./file-upload.component.scss'],
    standalone: false
})
export class FileUploadComponent {
    @Input() chooseLabel?: string;
    @Input() chooseIcon?: string;
    @Input() showPreview = true;
    @Input() imageSrc: string | null = null;
    @Input() accept?: string;
    @Input() maxFileSize?: number;
    @Output() imageSrcChange = new EventEmitter<string | null>();
    @Output() fileChange = new EventEmitter<File>();

    onFileSelect(event: FileUploadHandlerEvent) {
        const file = event.files[0];
        this.fileChange.emit(file);
        const reader = new FileReader();

        reader.onload = (e) => {
            if (e.target?.result && typeof e.target.result === 'string') {
                this.imageSrc = e.target.result;
                this.imageSrcChange.emit(this.imageSrc);
            }
        };

        reader.readAsDataURL(file);
    }
}