import { request, ListPageRes } from "../../request"
import { PlanPageParam, PlanQuery, PlanCreateCmd, PlanUpdateCmd, PlanApprovalCmd, SendPurchaseToSupplierCmd, UpdateRemark } from "./types"
import { Purchase } from "windingflow-ui/utils/types/entities"
export default {
  list: (params?: PlanQuery) => request<Purchase[]>({ url: "/plans", method: "get", params }),
  page: (params?: PlanPageParam) => request<ListPageRes<Purchase>>({ url: "/plans/page", method: "get", params }),
  save: (data: PlanCreateCmd) => request<void>({ url: "/plans", method: "post", data }),
  update: (data: PlanUpdateCmd) => request<void>({ url: "/plans", method: "patch", data }),
  approval: (data: PlanApprovalCmd) => request<void>({ url: "/plans/approval", method: "patch", data }),
  remark: (data: UpdateRemark) => request({ url: "/plans/remark", method: "patch", data }),
  requestApproval: (id: string) => request<void>({ url: "/plans/" + id + "/approval", method: "post" }),
  detail: (id: string) => request<Purchase>({ url: "/plans/" + id, method: "get", params: { r: Math.random() } }),
  delete: (id: string) => request<void>({ url: "/plans/" + id, method: "delete" }),
  confirm: (id: string) => request<void>({ url: `/plans/${id}/confirm`, method: "post" }),
  cancel: (id: string) => request({ url: `/plans/${id}/cancel`, method: "post" }),
}
