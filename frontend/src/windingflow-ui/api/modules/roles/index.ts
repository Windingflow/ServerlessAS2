import { request, ListPageRes, ListPageQuery } from "../../request"
import { RoleByIdParam, RoleRepo, RoleRow, PermTreeItem } from "./types"
import { CreateRoleCmd } from "./types"
export default {
  page: (params?: { name?: string } & ListPageQuery) => request<ListPageRes<RoleRow>>({ url: "/api/roles/page", method: "get", params }),
  getRoleById: (opt: RoleByIdParam) => request<RoleRepo>({ method: "GET", url: "/api/roles/" + opt.id + "/perm/tree/" + opt.appId }),
  permTree: () => request<PermTreeItem[]>({ method: "GET", url: "/api/roles/perm/tree" }),
  save: (data: CreateRoleCmd) => request<void>({ url: "/api/roles", method: "post", data }),
  update: (data: CreateRoleCmd) => request<void>({ url: "/api/roles", method: "patch", data }),
  // detail: (id: string) => request<AppRow>({ url: "/apps/" + id, method: "get" }),
  delete: (id: string) => request<void>({ url: "/api/roles/" + id, method: "delete" }),
  list: (params?: { name?: string }) => request<RoleRow[]>({ url: "/api/roles", method: "get", params }),
}
