import { request, ListPageRes } from "../../request"
import { ApprovalFlowListParam, CreateApprovalFlowCmd, UpdateApprovalFlowCmd } from "./types"
import { ApprovalFlow } from "../../../utils/types"
export default {
  list: (params?: ApprovalFlowListParam) => request<ApprovalFlow[]>({ url: "/approval-flows/purchase", method: "get", params }),
  save: (data: CreateApprovalFlowCmd) => request<void>({ url: "/approval-flows/purchase", method: "post", data }),
  update: (data: UpdateApprovalFlowCmd) => request<void>({ url: "/approval-flows/purchase", method: "patch", data }),
  detail: (id: string) => request<ApprovalFlow>({ url: "/approval-flows/purchase/" + id, method: "get" }),
  delete: (id: string) => request<void>({ url: "/approval-flows/purchase/" + id, method: "delete" }),
}
