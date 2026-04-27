import { request, ListPageRes } from "../../request"
import { CreateUserCmd, UpdateUserCmd, UserRow } from "./types"

export default {
  page: (params?: { name?: string; page?: number; size?: number; sort?: string }) => request<ListPageRes<UserRow>>({ url: "/api/users/page", method: "get", params }),
  save: (data: CreateUserCmd) => request<void>({ url: "/api/users", method: "post", data }),
  update: (data: UpdateUserCmd) => request<void>({ url: "/users", method: "patch", data }),
  // detail: (id: string) => request<AppRow>({ url: "/apps/" + id, method: "get" }),
  delete: (id: string) => request<void>({ url: "/api/users/" + id, method: "delete" }),
  sendSetPasswordEmail: (id: string) => request<void>({ url: "/api/users/" + id + "/activation-email", method: "post" }),
  sendChangePasswordEmail: (id: string) => request({ url: `/api/users/${id}/change-password-email`, method: "post" }),
}
