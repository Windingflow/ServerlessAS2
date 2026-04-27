import { request, ListPageRes } from "../../../request"
import { NoPagePaymentQuery, PaymentQuery, CreatePaymentCmd, UpdatePaymentCmd, SubmitApprovalCmd, SavePayRecordCmd } from "./types"
import { Payment } from "windingflow-ui/utils/types"
export default {
  page: (params?: PaymentQuery) => request<ListPageRes<Payment>>({ url: "/supplier/api/payments/page", method: "get", params }),

  detail: (id: string) => request<Payment>({ url: "/supplier/api/payments/" + id, method: "get" }),

  list: (params: NoPagePaymentQuery) => request<Payment[]>({ url: "/supplier/api/payments", method: "get", params }),
}
