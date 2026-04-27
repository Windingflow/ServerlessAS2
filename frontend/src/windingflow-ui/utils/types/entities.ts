import { Market, ApprovalFlowType, ApprovalFlowRule, ShipBy, DraftRejectType, PartnerType } from "./enums"
import { Address, PayTerm, PurchaseItem, ApprovalFlowItem, Length, Weight, ShipmentItem, ObjectFile, UnitCost, InvoiceItem, DownPaymentItem, PayRecord, ApprovalFlowItemInfo, ApprovalFlowInfo, RejectUserInfo, PaymentItem, SupplierInfo, Money, WarehouseInfo, UserInfo, DeliveryToInfo } from "./types"

export interface Product {
  id: string
  sku: string
  name: string
  supplierIds: string[]
  type: number
  length: Length
  width: Length
  height: Length
  weight: Weight
  markets: string[]
  remark: string
  image: Image
  appId: string
  tenantId: string
  creatorId: string
  createAt: string
  updateAt: string
}
export interface ProductPrice {
  id: string
  productId: string
  supplierId: string
  unitCost: Money
  qty: number
  effectiveDate: string
  archiveDate: string
  appId: string
  tenantId: string
  creatorId: string
  createAt: string
  [key: string]: any
}

export interface Image {
  path: string
}
export interface Partner {
  id: string
  name: string
  address: Address
  payTerm: PayTerm
  tel: string
  email: string
  emailcc: string
  fax: string
  remark: string
  /**
   * supplier: 0, forwarder: 1
   */
  type: number
}

export interface ShipmentNo {
  id: string
  no: string
}
export interface Purchase {
  id: string
  no: string
  supplier: SupplierInfo
  deliveryTo: DeliveryToInfo
  market: Market
  orderDate: string
  items: PurchaseItem[]
  applicant: ApprovalFlowItemInfo
  approvalFlows: ApprovalFlowInfo[]
  rejectReason?: string
  rejectUserInfo: RejectUserInfo
  /**
   * 1.Draft, 2.RequestedApproval, 3.Approved, 4.Awaiting, 5.Confirmed, 6.Done, 7.Canceled
   */
  status: number
  rejectType: DraftRejectType
  remark: string
  attachments: ObjectFile[]
  total: Money
  shipments: ShipmentNo[]
  confirmedAt: string
  subscribers: UserInfo[]

  appId: string
  tenantId: string
  ownerId: string
  createAt: string
  updateAt: string

  downPayment: Money
}
export interface ApprovalFlow {
  id: string
  type: ApprovalFlowType
  step: number
  name: string
  items: ApprovalFlowItem[]
  rule: ApprovalFlowRule

  appId: string
  tenantId: string
  creatorId: string
  createAt: Date
  updateAt: Date
}
export interface Shipment {
  id: string
  no: string
  /**
   * Draft(1), RequestInstruction(2), Confirmed(3), Shipping(4), Delivered(5);
   */
  status: number
  supplierId: string
  shipBy: ShipBy
  destination: string
  forwarderId: string
  containerType: number // TODO
  containerNo: string
  blNo: string
  sealNo: string
  pickup: Address
  deliveryTo: DeliveryToInfo
  portOfLoading: string
  portOfDestination: string
  etd: string
  eta: string
  ata: string
  crd: string
  items: ShipmentItem[]
  attachments: ObjectFile[]
  remark: string
  appId: string
  tenantId: string
  creatorId: string
  createAt: string
  updateAt: string
  subscribers: UserInfo[]

  piInvoices?: Invoice[]
  combineShipmentIds: string[]
  combineShipments: Shipment[]
}

/**
 * auth server
 */
export interface User {
  id: string
  username: string
  tenantId: string
  nickname: string
  fullname: string
  email: string
  roleId: string
  enabled: number
  creatorId: string
  createAt: string
}
export interface Sign {
  id: string
  name: string
  image: {
    path: string
    url: string
    size: number
    etag: string
  }
  ownerId: string
  creatorId: string
  tenantId: string
  createAt: string
}

export interface SerialNumber {
  id: string
  sku: string
  customer: string
  batchNumber: string
  year: string
  week: string
  productLine: string
  startNumber: string
  qty: number
  appId: string
  tenantId: string
  creatorId: string
  createAt: Date
  updateAt: Date
}

export interface SupplierUser {
  id: string
  supplierId: string
  username: string
  password: string
  enabled: boolean
  appId: string
  creatorId: string
  tenantId: string
  createAt: Date
  updateAt: Date
}

export interface Invoice {
  appId: string
  appliedTotal: UnitCost
  paidTotal: UnitCost
  attachments: ObjectFile[]
  createAt: Date
  creatorId: string
  customerNo: string
  downPayments: DownPaymentItem[]
  due: string
  id: string
  items: InvoiceItem[]
  no: string
  invoiceNo?: number
  fromSupplier?: number
  partnerId: string
  partnerType: number
  products: ShipmentItem[]
  purchaseId: string
  remark: string
  shipmentId: string
  status: number
  tenantId: ""
  total: UnitCost
  type: number
  updateAt: Date
  balance: Money
  [key: string]: any
}

export interface Payment {
  id: string
  status: number
  partnerType: PartnerType
  partnerId: string
  no: string
  items: PaymentItem[]
  payRecords: PayRecord[]
  total: Money
  paidTotal: Money
  applicant: ApprovalFlowItemInfo
  approvalFlows: ApprovalFlowInfo[]
  rejectUserInfo: RejectUserInfo
  rejectReason: string
  remark: string

  appId: string
  tenantId: string
  creatorId: string
  createAt: string
  updateAt: string
}
export interface AddressInfo extends Address {
  id: string
  warehouse: WarehouseInfo
  appId: string
  tenantId: string
  creatorId: string
  createAt: string
  updaterId: string
  updateAt: string
  [key: string]: any
}
export interface CompanyProfile {
  id: string
  website: string
  logo: ObjectFile
  email: string

  city: string
  country: string
  name: string
  phone: string
  state: string
  street1: string
  street2: string
  zip: string
}
