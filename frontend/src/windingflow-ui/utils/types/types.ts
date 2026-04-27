import { PayType, LengthUnit, WeightUnit, VolumeUnit, ProductType } from "./enums"
import { Product, Invoice } from "./entities"
export interface Address {
  name: string
  street1: string
  street2: string
  city: string
  state: string
  zip: string
  country: string
  phone: string
}
export interface DeliveryToInfo extends Address {
  supplier: number
  id: string
  warehouse: { id: string; name: string; region: number }
}
export interface PayTerm {
  downPayment: number | null | "fixAmount"
  fixAmount?: number | null
  payType: PayType
  netDay: number
}
export interface PurchaseItem {
  product: Product
  qty: number
  unitCost: Money
  estimateDelivery: string
  qtyShipped: number
  lineNum: string
}
export interface Money {
  amount: number
  /**
   * USD, CNY
   */
  unit: string
}
export interface ObjectFileAttachDto {
  [x: string]: any
  name: string
  path: string
  loading?: boolean
  uid?: number
}
export interface ObjectFile {
  name: string
  path: string
  size: number
  etag: string
  url?: string
}
export interface ApprovalFlowItem {
  approver: UserInfo
  signer: UserInfo
}
export interface UserInfo {
  id: string
  username: string
  nickname: string
}
export interface Length {
  val: number
  unit: LengthUnit
}
export interface Weight {
  val: number
  unit: WeightUnit
}
export interface Volume {
  val: number
  unit: VolumeUnit
}
export interface ProductInfo {
  sku: string
  name: string
  length: Length
  width: Length
  height: Length
  weight: Weight
  markets: string[]
  type: ProductType
}
export interface ShipmentItem {
  purchaseNo: string
  purchaseLineNum: string
  lineNum: string
  product: ProductInfo
  qty: number
  unitCost: Money
  sns: string[]
  weight: Weight
  volume: Volume
  qtyShipped?: number
  deliveryTo?: DeliveryToInfo // 后端没有返，前端在处理数据时会带上这个参数
}
export interface SupplierInfo {
  id: string
  name: string
  address: Address
  payTerm: PayTerm
  tel: string
  email: string
  emailcc: string
  fax: string
}

export interface UnitCost {
  amount: number
  unit: string
  exRate: string | number
  exAmount: string | number
  exUnit: string
  [key: string]: any
}

export interface DownPaymentItem {
  invoiceId: string
  invoiceNo: string
  invoiceType: string
  name: string
  purchaseId: string
  purchaseNo: string
  qty: number
  cost: UnitCost
}

export interface InvoiceItem {
  name: string
  qty: number
  unitCost: UnitCost
}
export interface PayRecord {
  payAt: string
  attachments: ObjectFile[]
  amount: Money
}
export interface UserSignInfo extends UserInfo {
  signImage: ObjectFile
}
export interface ApprovalFlowItemInfo {
  approver: UserInfo
  signer: UserSignInfo
  complete: number
}
export interface ApprovalFlowInfo {
  step: number
  name: string
  items: ApprovalFlowItemInfo[]
  /**
   * "1.ANY 2.ALL"
   */
  rule: number
  /**
   * "0.False, 1.True"
   */
  complete: number
}
export interface RejectUserInfo {
  username: string
  nickname: string
}
export interface PaymentItem {
  invoiceId: string
  toInvoice: Money
  invoice: Invoice
}
export interface WarehouseInfo {
  appId: string
  name: string
  region: string
  id?: string
}
