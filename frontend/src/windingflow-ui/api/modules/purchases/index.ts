import { request, ListPageRes } from "../../request"
import { PurchasesPageParam, PurchasesQuery, PurchasesCreateCmd, PurchasesUpdateCmd, PurchasesApprovalCmd, SendPurchaseToSupplierCmd, UpdateRemark } from "./types"
import { Purchase } from "windingflow-ui/utils/types/entities"
export default {
  list: (params?: PurchasesQuery) => request<Purchase[]>({ url: "/purchases", method: "get", params }),
  page: (params?: PurchasesPageParam) => request<ListPageRes<Purchase>>({ url: "/purchases/page", method: "get", params }),
  save: (data: PurchasesCreateCmd) => request<void>({ url: "/purchases", method: "post", data }),
  requestApproval: (id: string) => request<void>({ url: "/purchases/" + id + "/approval", method: "post" }),
  update: (data: PurchasesUpdateCmd) => request<void>({ url: "/purchases", method: "patch", data }),
  detail: (id: string) => request<Purchase>({ url: "/purchases/" + id, method: "get", params: { r: Math.random() } }),
  delete: (id: string) => request<void>({ url: "/purchases/" + id, method: "delete" }),
  approval: (data: PurchasesApprovalCmd) => request<void>({ url: "/purchases/approval", method: "patch", data }),
  toSupplier: (data: SendPurchaseToSupplierCmd) => request<void>({ url: `/purchases/send-to-supplier`, method: "post", data }),
  accept: (data: { accept: number; id: string }) => request<void>({ url: `/purchases/accept`, method: "post", data }),
  complete: (id: string) => request<void>({ url: `/purchases/${id}/complete`, method: "post" }),
  cancel: (id: string) => request({ url: `/purchases/${id}/cancel`, method: "post" }),
  cancelPreflight: (id: string) => request({ url: `/purchases/${id}/cancel-preflight`, method: "get" }),
  updateRemark: (data: UpdateRemark) => request({ url: "/purchases/remark", method: "patch", data }),
}
