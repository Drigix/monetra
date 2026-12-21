import { Settlement } from "@entities/settlement.model";
import { Investment } from "@entities/investment.model";
import { ButtonClickType } from "./button-click.types";
import { PriceType } from "./price.types";

export type EmitSettlementPreviewType = {
  buttonClickType: ButtonClickType;
  settlement: Settlement | Investment;
  priceType: PriceType
};
