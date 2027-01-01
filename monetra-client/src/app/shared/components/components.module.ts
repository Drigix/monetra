import { NgModule } from '@angular/core';
import { DateChangerComponent } from './date-changer/date-changer.component';
import { CommonModule } from '@angular/common';
import { ToolbarModule } from 'primeng/toolbar';
import { ButtonModule } from 'primeng/button';
import { SettlementPreviewComponent } from './settlement-preview/settlement-preview.component';
import { DialogService } from 'primeng/dynamicdialog';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { FormComponent } from './form/form.component';
import { FormGridComponent } from './form/form-grid/form-grid.component';
import { FormControlComponent } from './form/form-control/form-control.component';
import { InputTextModule } from 'primeng/inputtext';
import { DatePickerModule } from 'primeng/datepicker';
import { PanelModule } from 'primeng/panel';
import { FieldsetModule } from 'primeng/fieldset';
import { DividerModule } from 'primeng/divider';
import { SumarrizerSettlementComponent } from './sumarrizer-settlement/sumarrizer-settlement.component';
import { MeterGroupModule } from 'primeng/metergroup';
import { CardModule } from 'primeng/card';
import { ChartModule } from 'primeng/chart';
import { SettlementYearChartComponent } from './settlement-year-chart/settlement-year-chart.component';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { ConfirmationService } from 'primeng/api';
import { InputNumberModule } from 'primeng/inputnumber';
import { SettlementSavingChartComponent } from './settlement-saving-chart/settlement-saving-chart.component';
import { ProfitLineChartComponent } from './profit-line-chart/profit-line-chart.component';
import { IconFieldModule } from 'primeng/iconfield';
import { InputIconModule } from 'primeng/inputicon';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { FloatLabelModule } from 'primeng/floatlabel';
import { CascadeSelectModule } from 'primeng/cascadeselect';
import { SelectModule } from "primeng/select";
import { DataExtractorSelectComponent } from './data-extractor-select/data-extractor-select.component';
import { SplitButtonModule } from 'primeng/splitbutton';
import { DataExtractorService } from '@services/data-extractor.service';
import { RadioButtonModule } from 'primeng/radiobutton';
import { AccordionModule } from 'primeng/accordion';
import { MenuModule } from 'primeng/menu';
import { DataViewModule } from 'primeng/dataview';
import { CustomStockCompanyDataViewComponent } from './custom-stock-company-data-view/custom-stock-company-data-view.component';
import { FileUploadModule } from 'primeng/fileupload';
import { FileUploadComponent } from './file-upload/file-upload.component';
import { InstrumentIconComponent } from './instrument-icon/instrument-icon.component';
import { PasswordModule } from 'primeng/password';
import { CheckboxModule } from 'primeng/checkbox';
import { TagModule } from 'primeng/tag';
import { TableModule } from 'primeng/table';
import { SelectButtonModule } from 'primeng/selectbutton';
import { ProgressBarModule } from 'primeng/progressbar';
import { SettlementBalanceChartComponent } from './settlement-balance-chart/settlement-balance-chart.component';
import { SettlementBalanceCategoryListViewComponent } from './settlement-balance-category-list-view/settlement-balance-category-list-view.component';
import { SumOrgSpinnerDirective } from '@shared/directives/spinner/spinner.directive';
import { SumOrgSpinnerComponent } from '@shared/directives/spinner/spinner.component';
import {TooltipModule} from 'primeng/tooltip';
@NgModule({
  imports: [
    CommonModule,
    ToolbarModule,
    ButtonModule,
    ReactiveFormsModule,
    TranslateModule,
    InputTextModule,
    DatePickerModule,
    PanelModule,
    FieldsetModule,
    DividerModule,
    MeterGroupModule,
    CardModule,
    ChartModule,
    ConfirmDialogModule,
    InputNumberModule,
    AutoCompleteModule,
    IconFieldModule,
    InputIconModule,
    FormsModule,
    FloatLabelModule,
    CascadeSelectModule,
    SelectModule,
    SplitButtonModule,
    RadioButtonModule,
    AccordionModule,
    MenuModule,
    DataViewModule,
    FileUploadModule,
    PasswordModule,
    CheckboxModule,
    TagModule,
    TableModule,
    SelectButtonModule,
    ProgressBarModule,
    SumOrgSpinnerComponent,
    SumOrgSpinnerDirective,
    TooltipModule
  ],
  exports: [
    CommonModule,
    FormsModule,
    DateChangerComponent,
    ToolbarModule,
    ButtonModule,
    SettlementPreviewComponent,
    FormComponent,
    FormGridComponent,
    FormControlComponent,
    ReactiveFormsModule,
    TranslateModule,
    InputTextModule,
    DatePickerModule,
    PanelModule,
    FieldsetModule,
    DividerModule,
    SumarrizerSettlementComponent,
    CardModule,
    ChartModule,
    SettlementYearChartComponent,
    ConfirmDialogModule,
    InputNumberModule,
    AutoCompleteModule,
    SettlementSavingChartComponent,
    ProfitLineChartComponent,
    IconFieldModule,
    InputIconModule,
    FloatLabelModule,
    CascadeSelectModule,
    SelectModule,
    DataExtractorSelectComponent,
    RadioButtonModule,
    AccordionModule,
    MenuModule,
    DataViewModule,
    CustomStockCompanyDataViewComponent,
    FileUploadComponent,
    InstrumentIconComponent,
    PasswordModule,
    CheckboxModule,
    TagModule,
    TableModule,
    SelectButtonModule,
    SettlementBalanceChartComponent,
    SettlementBalanceCategoryListViewComponent,
    SumOrgSpinnerComponent,
    SumOrgSpinnerDirective,
    TooltipModule
  ],
  declarations: [
    DateChangerComponent,
    SettlementPreviewComponent,
    FormComponent,
    FormGridComponent,
    FormControlComponent,
    SumarrizerSettlementComponent,
    SettlementYearChartComponent,
    SettlementSavingChartComponent,
    ProfitLineChartComponent,
    DataExtractorSelectComponent,
    CustomStockCompanyDataViewComponent,
    FileUploadComponent,
    InstrumentIconComponent,
    SettlementBalanceChartComponent,
    SettlementBalanceCategoryListViewComponent
  ],
  providers: [
    DialogService,
    TranslateService,
    ConfirmationService,
    DataExtractorService
  ],
})
export class ComponentsModule { }
