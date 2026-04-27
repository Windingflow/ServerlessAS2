import { request, ListPageRes } from "../../request"
import { ListParam, CreateCmd, UpdateCmd } from "./types"
import { AddressInfo } from "../../../utils/types"
export default {
  list: (params?: ListParam) => request<ListPageRes<AddressInfo>>({ url: "/address-infos", method: "get", params }),
  save: (data: CreateCmd) => request<void>({ url: "/address-infos", method: "post", data }),
  update: (data: UpdateCmd) => request<void>({ url: "/address-infos", method: "patch", data }),
  detail: (id: string) => request<AddressInfo>({ url: "/address-infos/" + id, method: "get" }),
  delete: (id: string) => request<void>({ url: "/address-infos/" + id, method: "delete" }),
}
