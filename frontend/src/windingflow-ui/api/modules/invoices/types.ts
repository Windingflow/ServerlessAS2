import { ListPageQuery } from "./../../request"
import { UnitCost, ObjectFile, DownPaymentItem, InvoiceItem, ShipmentItem, PartnerType } from "windingflow-ui/utils/types"

export interface InvoicePageParam extends ListPageQuery {
  partnerId?: string
  partnerType?: PartnerType
  status?: string
  type?: string
}

export interface InvoiceParam extends ListPageQuery {
  partnerId?: string
  partnerType?: string
  status?: number | string
  type?: string | number
}

export interface CreateInvoiceCmd {
  appliedTotal: UnitCost
  attachments: ObjectFile[]
  customerNo: string
  downPayments: DownPaymentItem[]
  due: string
  items: InvoiceItem[]
  partnerId: string
  partnerType: number
  products: ShipmentItem[]
  purchaseId: string
  remark: string
  shipmentId: string
  total: UnitCost
  type: string | number
  [key: string]: any
}

export interface UpdateInvoiceCmd {
  id: string
  appliedTotal: UnitCost
  attachments: ObjectFile[]
  customerNo: string
  downPayments: DownPaymentItem[]
  due: string
  items: InvoiceItem[]
  partnerId: string
  partnerType: number
  products: ShipmentItem[]
  purchaseId: string
  remark: string
  shipmentId: string
  total: UnitCost
  type: string | number
  [key: string]: any
}

export interface InvoiceApprovalCmd {
  /**
   * 	0.Reject, 1.Approve
   */
  approve: number
  /**
   * purchaseId
   */
  id: string
  rejectReason?: string
}
