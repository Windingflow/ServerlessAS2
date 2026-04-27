import { Market, PurchaseItem, ObjectFileAttachDto } from "windingflow-ui/utils/types"
import { Address, SupplierInfo, UserInfo } from "windingflow-ui/utils/types/types"
export interface PlanPageParam {
  name?: string
  status?: number
  supplierId?: string
}

export interface PlanQuery {
  no?: string
  market?: string
  status?: number | string
  supplierId?: string
}

export interface PlanCreateCmd {
  supplier: SupplierInfo
  market: Market
  orderDate: string
  remark: string
  orderDetails: PurchaseItem[]
  deliveryTo: Address
  attachments: ObjectFileAttachDto[]
  subscribers: UserInfo[]

  //后端不需要status，这里是方便编辑时做判断的
  status?: number
}
export interface PlanUpdateCmd {
  id: string
  supplier: SupplierInfo
  market: Market
  orderDate: string
  orderDetails: PurchaseItem[]
}

export interface PlanApprovalCmd {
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
