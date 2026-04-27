export enum Market {
  US = "US",
  EU = "EU",
}
export enum ProductType {
  PRODUCT = 1,
  COMPONENT = 2,
}
export enum PayType {
  IMMEDIATELY = 0,
  BEFORE_SHIPMENT = 1,
  ON_DELIVERED_TO_PORT = 2,
  ON_WAREHOUSE_RECEIVED = 3,
  OA = 4,
}
export enum DeliveryMethod {
  SP = "SP",
  LTL = "LTL",
}
export enum AppType {
  Purchase = 0,
  Warehouse = 1,
  Accounting = 2,
  Order = 3,
  Product = 4,
}
export enum ApprovalFlowType {
  PurchaseOrderApproval = 1,
  PaymentApproval = 2,
}
export enum ApprovalFlowRule {
  ANY = 1,
  ALL = 2,
}
export enum RoleCategory {
  SuperAdmin = 0,
  Admin = 1,
  General = 2,
}
export enum LengthUnit {
  IN = "IN",
  MM = "MM",
}

export enum WeightUnit {
  LB = "LB",
  KG = "KG",
}
export enum VolumeUnit {
  CBM = "CBM",
}
export enum PartnerType {
  supplier = 0,
  forwarder = 1,
}
export enum ShipBy {
  Air = "Air",
  Sea = "Sea",
  Road = "Road",
}

export enum CurrencyType {
  USD = "USD",
  RMB = "CNY",
}

export enum InvoiceType {
  "Proforma Invoice" = 1,
  "Down Payment" = 2,
  "Other" = 3,
}
export enum DraftRejectType {
  approver = 0,
  supplier = 1,
}
export enum PurchaseType {
  General = 0,
  "Direct Import" = 1,
}
