import { request, ListPageRes } from "../../request"
import { NoPagePaymentQuery, PaymentQuery, CreatePaymentCmd, UpdatePaymentCmd, SubmitApprovalCmd, SavePayRecordCmd, BatchPayRecordsParam } from "./types"
import { Payment } from "windingflow-ui/utils/types"
import { UpdateRemark } from "../purchases/types"
export default {
  page: (params?: PaymentQuery) => request<ListPageRes<Payment>>({ url: "/payments/page", method: "get", params }),
  save: (data: CreatePaymentCmd) => request<void | { id: string }>({ url: "/payments", method: "post", data }),
  update: (data: UpdatePaymentCmd) => request<void>({ url: "/payments", method: "patch", data }),
  detail: (id: string) => request<Payment>({ url: "/payments/" + id, method: "get" }),
  delete: (id: string) => request<void>({ url: "/payments/" + id, method: "delete" }),
  requestApproval: (id: string) => request<void>({ url: "/payments/" + id + "/approval", method: "post" }),
  approval: (data: SubmitApprovalCmd) => request<void>({ url: "/payments/approval", method: "patch", data }),
  payRecords: (data: SavePayRecordCmd) => request<void>({ url: "/payments/pay-records", method: "patch", data }),
  cancel: (id: string) => request({ url: `/payments/${id}/cancel`, method: "post" }),
  list: (params: NoPagePaymentQuery) => request<Payment[]>({ url: "/payments", method: "get", params }),
  updateRemark: (data: UpdateRemark) => request({ url: "/payments/remark", method: "patch", data }),
  batchPayRecords: (data: BatchPayRecordsParam) => request({ url: "/payments/batch-pay-records", method: "patch", data }),
  postPayment: (id: string, message?) => request({ url: "/payments/" + id + "/post-payment", method: "patch", message }),
}
