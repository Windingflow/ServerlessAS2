import { ListPageQuery } from "windingflow-ui/api/request"
import { Money, PartnerType, ObjectFileAttachDto, PaymentItem } from "windingflow-ui/utils/types"

export interface NoPagePaymentQuery {
  invoiceId?: string
  no?: string
  partnerId?: string
  partnerType?: string
  status?: string
}

export interface PaymentQuery extends ListPageQuery {
  partnerId?: string
  partnerType?: string
  status?: string
  no?: string
}

export interface CreatePaymentCmd {
  partnerType: PartnerType
  partnerId: string
  items: PaymentItem[]
  total: Money
  remark: string

  [key: string]: any
}
export interface UpdatePaymentCmd {
  id: string
  partnerType: PartnerType
  partnerId: string
  items: PaymentItem[]
  total: Money
  remark: string
}
export interface SubmitApprovalCmd {
  id: string
  /**
   * 0.Reject, 1.Approve
   */
  approve: number
  rejectReason?: string
}
export interface SavePayRecordCmd {
  id: string
  payRecords: PayRecordDto[]
  paidTotal: Money
}
export interface PayRecordDto {
  payAt: string
  attachments: ObjectFileAttachDto[]
  amount: Money
}
