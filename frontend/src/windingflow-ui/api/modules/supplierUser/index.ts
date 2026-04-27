import { request, ListPageRes, ListPageQuery } from "../../request"
import { SupplierUserQuery, CreateSupplierUserCmd, UpdateSupplierUserCmd, EnableSupplierUserCmd } from "./types"
import { SupplierUser } from "windingflow-ui/utils/types"

export default {
  list: (params?: SupplierUserQuery & ListPageQuery) => request<ListPageRes<any>>({ url: "/api/supplier-users/page", method: "get", params }),
  create: (data: CreateSupplierUserCmd) => request<void>({ url: "/api/supplier-users", method: "post", data }),
  update: (data: UpdateSupplierUserCmd) => request<void>({ url: "/api/supplier-users", method: "patch", data }),
  enable: (data: EnableSupplierUserCmd) => request<void>({ url: "/api/supplier-users/enable", method: "patch", data }),
  changePassword: (data: { id: string; password: string }) => request<void>({ url: "/api/supplier-users/pwd", method: "patch", data }),
  detail: (id: string) => request<SupplierUser>({ url: "/api/supplier-users/" + id }),
}
