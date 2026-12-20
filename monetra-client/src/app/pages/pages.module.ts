import { NgModule } from '@angular/core';
import { SettlementsComponent } from './settlements/settlements.component';
import { PagesRoutingModule } from './pages-routing.module';
import { SharedModule } from '@shared/shared.module';
import { SettlementDialogComponent } from './settlements/settlement-dialog/settlement-dialog.component';
import { } from '@angular/common/http';
import { SettlementsService } from '@services/settlement.service';
import { SettlementSavingDialogComponent } from './settlements/settlement-saving-dialog/settlement-saving-dialog.component';
import {
  SoldInvestmentDialogComponent
} from "@pages/settlements/sold-investment-dialog/sold-investment-dialog.component";
import { MessageService } from "primeng/api";
import {
  UnrealizedProfitDialogComponent
} from "@pages/settlements/unrealized-profit-dialog/unrealized-profit-dialog.component";
import { DataExtractorDialogComponent } from './settlements/data-extractor-dialog/data-extractor-dialog.component';
import { MarketDataService } from '@services/market-data.service';
import { StockCompaniesComponent } from './stock-comapnies/stock-companies.component';
import { StockCompaniesActionDialogComponent } from './stock-comapnies/stock-companies-action-dialog/stock-companies-action-dialog.component';
import { LoginPageComponent } from './login-page/login-page.component';

@NgModule({
  imports: [
    PagesRoutingModule,
    SharedModule
  ],
  exports: [
    PagesRoutingModule,
    SettlementsComponent,
    SettlementDialogComponent,
    SettlementSavingDialogComponent,
    SoldInvestmentDialogComponent,
    UnrealizedProfitDialogComponent,
    DataExtractorDialogComponent,
    StockCompaniesComponent,
    StockCompaniesActionDialogComponent,
    LoginPageComponent
  ],
  declarations: [
    SettlementsComponent,
    SettlementDialogComponent,
    SettlementSavingDialogComponent,
    SoldInvestmentDialogComponent,
    UnrealizedProfitDialogComponent,
    DataExtractorDialogComponent,
    StockCompaniesComponent,
    StockCompaniesActionDialogComponent,
    LoginPageComponent
  ],
  providers: [
    SettlementsService,
    MessageService,
    MarketDataService,
  ],
})
export class PagesModule { }
