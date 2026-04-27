import { request, ListPageRes, ListPageQuery } from "../../request"
import { InvoicePageParam, InvoiceParam, CreateInvoiceCmd, UpdateInvoiceCmd } from "./types"
import { Invoice } from "windingflow-ui/utils/types"
import { UpdateRemark, InvoiceApprovalCmd } from "../purchases/types"

export default {
  list: (params: InvoiceParam) => request<Invoice[]>({ url: "/invoices", method: "get", params }),
  page: (params: InvoicePageParam & ListPageQuery) => request<ListPageRes<Invoice>>({ url: "/invoices/page", method: "get", params }),
  save: (data: CreateInvoiceCmd) => request<void>({ url: "/invoices", method: "post", data }),
  update: (data: UpdateInvoiceCmd) => request<void>({ url: "/invoices", method: "patch", data }),
  detail: (id: string) => request<Invoice>({ url: "/invoices/" + id, method: "get" }),
  delete: (id: string) => request({ url: "/invoices/" + id, method: "delete" }),
  confirm: (id: string) => request({ url: "/invoices/" + id + "/confirm", method: "post" }),
  cancel: (id: string) => request({ url: `/invoices/${id}/cancel`, method: "post" }),
  updateRemark: (data: UpdateRemark) => request({ url: "/invoices/remark", method: "patch", data }),
  references: (id: string) => request({ url: "/invoices/shipment-references/" + id, method: "get" }),
  reject: (id: string) => request({ url: `/invoices/${id}/reject`, method: "post" }),
  requestApproval: (id: string) => request({ url: `/invoices/${id}/approval`, method: "post" }),
  approval: (data: InvoiceApprovalCmd) => request<void>({ url: "/invoices/approval", method: "patch", data }),
  copyPIFiles: (id: string) => request({ url: "/invoices/copy-shipment-pi/" + id, method: "post" }),
}
