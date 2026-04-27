import { request, ListPageRes } from "../../request"
import { AppPageParam, AppCreateCmd, AppUpdateCmd, AppRow, AppVisible } from "./types"
export default {
  page: (params?: AppPageParam) => request<ListPageRes<AppRow>>({ url: "/apps/page", method: "get", params }),
  save: (data: AppCreateCmd) => request<void>({ url: "/apps", method: "post", data }),
  update: (data: AppUpdateCmd) => request<void>({ url: "/apps", method: "patch", data }),
  detail: (id: string) => request<AppRow>({ url: "/apps/" + id, method: "get" }),
  delete: (id: string) => request<void>({ url: "/apps/" + id, method: "delete" }),
  visible: () => request<AppVisible[]>({ method: "GET", url: "/api/apps/visible" }),
  grant: (data: { id: string; grantedAppIds: string[] }) => request<void>({ url: "/apps/grant", method: "post", data }),
  list: (params?: { name: string }) => request<AppRow[]>({ url: "/home/api/apps", method: "get", params }),
  credentials: (id: string) => request({ url: `/apps/${id}/show-credentials`, method: "post" }),
}
