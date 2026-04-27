import { ApprovalFlowType, ApprovalFlowItem, ApprovalFlowRule } from "../../../types"
export interface ApprovalFlowListParam {
  name?: string
  type: number
}
export interface CreateApprovalFlowCmd {
  name: string
  type: ApprovalFlowType
  step: number
  items: ApprovalFlowItem[]
  rule: ApprovalFlowRule
}
export interface UpdateApprovalFlowCmd {
  id: string
  name: string
  type: ApprovalFlowType
  step: number
  items: ApprovalFlowItem[]
  rule: ApprovalFlowRule
}
