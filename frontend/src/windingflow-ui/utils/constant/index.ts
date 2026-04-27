import { OptionItem } from "windingflow-ui"
import * as enums from "windingflow-ui/utils/types/enums"
import { $enum } from "ts-enum-util"
import i18n from "../locales"

const { t } = i18n.global

export const constant: { [key: string]: OptionItem[] } = {
  PurchaseStatus: [
    { label: t("common.draft"), value: 1, type: "gray", effect: "light" },
    { label: t("common.requestedApproval"), value: 2, type: "purple", effect: "dark" },
    { label: t("common.approved"), value: 3, type: "primary", color: "rgb(99, 102, 241)", effect: "dark" },
    { label: t("common.awaiting"), value: 4, type: "primary", color: "rgb(14, 165, 233)", effect: "dark" },
    { label: t("common.confirmed"), value: 5, type: "teal", effect: "dark" },
    { label: t("common.done"), value: 6, type: "success", effect: "dark" },
    { label: t("common.cancel"), value: 7, type: "danger", effect: "dark", single: true },
  ],
  ShipmentStatus: [
    { label: t("common.draft"), value: 1, type: "gray", effect: "light" },
    { label: t("common.requestInstruction"), value: 2, type: "purple", effect: "dark" },
    { label: t("common.instructionSent"), value: 3, type: "success", effect: "dark" },
    { label: t("common.shipping"), value: 4, type: "teal", effect: "dark" },
    { label: t("common.delivered"), value: 5, type: "primary", effect: "dark" },
    { label: t("common.cancel"), value: 6, type: "danger", effect: "dark", single: true },
  ],
  PaymentStatus: [
    { label: t("common.draft"), value: 1, type: "gray", effect: "light" },
    { label: t("common.posted"), value: 4, type: "success", effect: "dark" },
    { label: t("common.cancel"), value: 5, type: "danger", effect: "dark", single: true },
  ],
  PlanStatus: [
    { label: t("common.draft"), value: 1, type: "gray", effect: "light" },
    { label: t("common.requestedApproval"), value: 2, type: "purple", effect: "dark" },
    { label: t("common.approved"), value: 3, type: "primary", color: "rgb(99, 102, 241)", effect: "dark" },
    { label: t("common.awaiting"), value: 4, type: "primary", color: "rgb(14, 165, 233)", effect: "dark" },
    { label: t("common.confirmed"), value: 5, type: "teal", effect: "dark" },
    { label: t("common.done"), value: 6, type: "success", effect: "dark" },
    { label: t("common.cancel"), value: 7, type: "danger", effect: "dark", single: true },
  ],
  AppRegions: [
    { label: t("common.region.us-east-1"), value: 0 },
    // { label: t("common.region.us-east-2"), value: 1 },
    // { label: t("common.region.us-west-1"), value: 2 },
    { label: t("common.region.us-west-2"), value: 3 },
    // { label: t("common.region.eu-west-1"), value: 4 },
    // { label: t("common.region.eu-west-2"), value: 5 },
    // { label: t("common.region.eu-west-3"), value: 6 },
    // { label: t("common.region.eu-central-1"), value: 7 },
    // { label: t("common.region.eu-north-1"), value: 8 },
    // { label: t("common.region.ap-east-1"), value: 9 },
    // { label: t("common.region.ap-south-1"), value: 10 },
    // { label: t("common.region.ap-southeast-1"), value: 11 },
    // { label: t("common.region.ap-southeast-2"), value: 12 },
    // { label: t("common.region.ap-northeast-1"), value: 13 },
    // { label: t("common.region.ap-northeast-2"), value: 14 },
    // { label: t("common.region.sa-east-1"), value: 15 },
    { label: t("common.region.cn-north-1"), value: 16 },
    // { label: t("common.region.cn-northwest-1"), value: 17 },
    // { label: t("common.region.ca-central-1"), value: 18 },
    // { label: t("common.region.me-south-1"), value: 19 },
  ],
  InvoiceStatus: [
    { label: t("common.draft"), value: 1, effect: "light", type: "gray" },
    { label: t("common.awaiting"), value: 11, effect: "dark", type: "dark" },
    { label: t("common.open"), value: 2, effect: "dark", color: "", type: "teal" },
    { label: t("common.partialyPaid"), value: 21, type: "default", effect: "dark", color: "rgb(236, 72, 153)" },
    { label: t("common.paid"), value: 3, effect: "dark", type: "success" },
    { label: t("common.cancel"), value: 4, type: "danger", effect: "dark", single: true },
  ],
  ApprovalFlowType: [
    { label: t("common.ApprovalFlowTypeTip1"), value: 1 },
    { label: t("common.ApprovalFlowTypeTip2"), value: 2 },
  ],
  PayType: [
    { label: t("common.immediately"), value: 0 },
    { label: t("common.beforeShipment"), value: 1 },
    { label: t("common.afterShipment"), value: 5 },
    { label: t("common.onDeliveredToPort"), value: 2 },
    { label: t("common.onWarehouseReceived"), value: 3 },
    { label: t("common.oa"), value: 4 },
  ],
  ProductType: [
    { label: t("common.product"), value: 1 },
    { label: t("common.component"), value: 2 },
  ],
  PartnerType: [
    { label: t("common.supplier"), value: 0 },
    { label: t("common.forwarder"), value: 1 },
  ],
  PartnerSubType: [
    { label: t("common.forwarder"), value: 0 },
    { label: t("common.customsClearanceCompany"), value: 1 },
  ],
  ShipBy: [
    { label: t("constant.shipBy.air"), value: "Air" },
    { label: t("constant.shipBy.sea"), value: "Sea" },
    { label: t("constant.shipBy.road"), value: "Road" },
  ],
  InvoiceType: [
    { label: t("common.invoiceType.PI"), value: 1 },
    { label: t("common.invoiceType.DP"), value: 2 },
    { label: t("common.invoiceType.other"), value: 3 },
  ],
  PurchaseType: [
    { label: t("constant.purchaseType.general"), value: 0 },
    { label: t("constant.purchaseType.directImport"), value: 1 },
    { label: t("constant.purchaseType.aac"), value: 2 },
    { label: t("constant.purchaseType.mpc"), value: 3 },
  ],
  RoleCategory: [
    { label: t("common.roleCategory.superAdmin"), value: 0 },
    { label: t("common.roleCategory.admin"), value: 1 },
    { label: t("common.roleCategory.general"), value: 2 },
  ],
  AppType: [
    { label: t("common.appType.purchase"), value: 0 },
    { label: t("common.appType.warehouse"), value: 1 },
    { label: t("common.appType.accounting"), value: 2 },
    { label: t("common.appType.order"), value: 3 },
    { label: t("common.appType.product"), value: 4 },
    { label: t("common.appType.thirdParty"), value: -3 },
    { label: t("common.appType.ediGateway"), value: 5 },
    { label: t("common.appType.controlTower"), value: 6 },
  ],
  Market: [
    { label: t("common.market.us"), value: "US" },
    // { label: t("common.market.eu"), value: "EU" },
  ],
  CurrencyType: [
    { label: t("common.currencyType.usd"), value: "USD" },
    { label: t("common.currencyType.cny"), value: "CNY" },
  ],
  PaymentType: [
    { label: t("constant.paymentType.default"), value: 0 },
    { label: t("constant.paymentType.downPayment"), value: 1 },
  ],
  ContainerType: [
    { label: "20GP", value: 0 },
    { label: "40GP", value: 1 },
    { label: "40HQ", value: 2 },
    { label: "45HQ", value: 3 },
  ],
  Currency: [
    { label: "USD", value: "USD" },
    { label: "CNY", value: "CNY" },
  ],
}
Object.keys(enums).map((m) => {
  const enumObj = (<any>enums)[m]
  if (!constant[m]) {
    constant[m] = $enum(enumObj)
      .getKeys()
      .map((key) => {
        return {
          label: key,
          value: enumObj[key],
        }
      })
  }
})
export function getLabel(v: any, key: string | OptionItem[]) {
  let options = Array.isArray(key) ? key : constant[key]
  if (!options) {
    return v
  }
  const cur = options.find((a: any) => a.value == v)
  return (cur && cur.label) || v
}
export function getEnums(name: string) {
  return constant[name] || []
}
