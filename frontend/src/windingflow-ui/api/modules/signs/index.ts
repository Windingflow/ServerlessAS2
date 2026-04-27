import { request, ListPageRes } from "../../request"
import { CreateSignCmd, UpdateSignCmd } from "./types"
import { Sign } from "../../../types"
export default {
  page: (params?: { name?: string; page?: string; size?: string; sort?: string }) => request<ListPageRes<Sign>>({ url: "/api/signs/page", method: "get", params }),
  save: (data: CreateSignCmd) => request<void>({ url: "/api/signs", method: "post", data }),
  update: (data: UpdateSignCmd) => request<void>({ url: "/signs", method: "patch", data }),
  delete: (id: string) => request<void>({ url: "/api/signs/" + id, method: "delete" }),
}
