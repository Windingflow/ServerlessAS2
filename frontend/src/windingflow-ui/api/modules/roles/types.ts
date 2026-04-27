import { RoleCategory } from "@/types/enums"

export interface RoleByIdParam {
  id: string
  appId: string
}

export interface RoleRepo {
  children?: RoleRepo[]
  id: string
  name: string
  pid: string
}

export interface PermTreeItem {
  appType: number
  permissions: RoleRepo[]
  [key: number]: any
}

export interface RoleRow {
  id: string
  name: string
  category: RoleCategory
  tenantId?: string
  createAt: string
  permissions?: Permissions
  authorities?: any
  permissionList: (string | number)[][] //前端处理后数据
}

export interface Permissions {
  [key: string]: (number | string)[]
}

export interface CreateRoleCmd {
  name: string
  permissions: Permissions
  [key: string]: any
}
