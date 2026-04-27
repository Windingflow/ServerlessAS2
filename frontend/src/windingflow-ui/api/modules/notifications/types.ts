import { ListPageQuery } from "./../../request"
import { UnitCost, ObjectFile, DownPaymentItem, InvoiceItem, ShipmentItem, PartnerType } from "windingflow-ui/utils/types"

export interface NotifyRes {
  appId: string
  createAt: string
  creatorId: string
  id: string
  subscribers: SubscriberItem[]
  tenantId: string
  type: string
}
export interface NotifyParam {
  subscribers: SubscriberItem[]
}
export interface SubscriberItem {
  email: string
  id: string
  nickname: string
  username: string
}
