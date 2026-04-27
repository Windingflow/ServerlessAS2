import { UnitCost, ObjectFile, DownPaymentItem, InvoiceItem, ShipmentItem } from "windingflow-ui/utils/types"
import { ListPageQuery } from "windingflow-ui/api/request"

export interface SupplierInvoicesQuery {
  no?: string
  partnerId?: string
  partnerType?: string
  status?: string
  sort?: string
  type?: string
}
export interface InvoiceParam extends ListPageQuery {
  status?: number | string
  type?: number
}

export interface SupplierCreateInvoiceCmd {
  appliedTotal: UnitCost
  attachments: ObjectFile[]
  customerNo: string
  downPayments: DownPaymentItem[]
  due: string
  items: InvoiceItem[]
  partnerType: number
  products: ShipmentItem[]
  purchaseId: string
  remark: string
  shipmentId: string
  total: UnitCost
  type: string | number
  [key: string]: any
}

export interface SupplierUpdateInvoiceCmd {
  id: string
  appliedTotal: UnitCost
  attachments: ObjectFile[]
  customerNo: string
  downPayments: DownPaymentItem[]
  due: string
  items: InvoiceItem[]
  partnerType: number
  products: ShipmentItem[]
  purchaseId: string
  remark: string
  shipmentId: string
  total: UnitCost
  type: string | number
  [key: string]: any
}
