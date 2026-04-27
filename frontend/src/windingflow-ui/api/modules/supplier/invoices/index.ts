import { request, ListPageQuery, ListPageRes } from "../../../request"
import { SupplierInvoicesQuery, SupplierCreateInvoiceCmd, SupplierUpdateInvoiceCmd, InvoiceParam } from "./types"
import { Invoice } from "windingflow-ui/utils/types"

export default {
  list: (params: InvoiceParam) => request<Invoice[]>({ url: "/supplier/api/invoices", method: "get", params }),
  page: (params: SupplierInvoicesQuery & ListPageQuery) => request<ListPageRes<Invoice>>({ url: "/supplier/api/invoices/page", method: "get", params }),
  detail: (id: string) => request<Invoice>({ url: "/supplier/api/invoices/" + id, method: "get" }),
  save: (data: SupplierCreateInvoiceCmd) => request<void>({ url: "/supplier/api/invoices", method: "post", data }),
  update: (data: SupplierUpdateInvoiceCmd) => request<void>({ url: "/supplier/api/invoices", method: "patch", data }),
  delete: (id: string) => request({ url: "/supplier/api/invoices/" + id, method: "delete" }),
  confirm: (id: string) => request({ url: "/supplier/api/invoices/" + id + "/confirm", method: "post" }),
  cancel: (id: string) => request({ url: `/supplier/api/invoices/${id}/cancel`, method: "post" }),
  send: (id: string) => request({ url: `/supplier/api/invoices/${id}/send`, method: "post" }),
  copyPIFiles: (id: string) => request({ url: "/supplier/api/invoices/copy-shipment-pi/" + id, method: "post" }),
}
