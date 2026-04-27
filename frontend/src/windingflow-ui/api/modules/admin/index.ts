import { request } from "../../request"
import { Sign, User } from "../../../types"
import { AppParams, AppItem } from "./types"
export default {
  signs: () => request<Sign[]>({ url: "/admin/signs", method: "get" }),
  users: () => request<User[]>({ url: "/admin/users", method: "get" }),
  grantedApps: (params?: AppParams) => request<AppItem>({ url: "/admin/granted-apps", method: "get", params }),
}
