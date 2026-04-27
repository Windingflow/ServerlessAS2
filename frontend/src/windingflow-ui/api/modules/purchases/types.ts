import { Market, PurchaseItem, ObjectFileAttachDto } from "windingflow-ui/utils/types"
import { Address, SupplierInfo, UserInfo } from "windingflow-ui/utils/types/types"
export interface PurchasesPageParam {
  name?: string
  status?: number
  supplierId?: string
}

export interface PurchasesQuery {
  no?: string
  market?: string
  status?: number | string
  supplierId?: string
}

export interface PurchasesCreateCmd {
  supplier: SupplierInfo
  market: Market
  orderDate: string
  remark: string
  items: PurchaseItem[]
  deliveryTo: Address
  attachments: ObjectFileAttachDto[]
  subscribers: UserInfo[]
  //后端不需要status，这里是方便编辑时做判断的
  status?: number
}
export interface PurchasesUpdateCmd {
  id: string
  supplier: SupplierInfo
  market: Market
  orderDate: string
  items: PurchaseItem[]
}

export interface PurchasesApprovalCmd {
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

export interface SendPurchaseToSupplierCmd {
  id: string
  email: string
  emailcc: string
  subject: string
  body: string
}

export interface UpdateRemark {
  id: string
  remark: string
}
