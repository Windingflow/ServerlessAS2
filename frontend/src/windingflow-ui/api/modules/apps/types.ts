import { ListPageQuery } from "windingflow-ui/api/request"
import { AppType } from "../../../types/entities"
export interface AppPageParam extends ListPageQuery {
  name?: string
}
export interface AppCreateCmd {
  name: string
  type: AppType
  region: string
}
export interface AppUpdateCmd {
  id: string
  name: string
}
export interface AppRow {
  id: string
  name: string
  type: AppType
  region: string
  grantedAppIds?: string[]
  tenantId: string
  ownerId: string
  createAt: string
  updateAt: string
}

export interface AppVisible {
  createAt: string
  id: string
  link: string
  name: string
  type: number
}
