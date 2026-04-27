import { request, ListPageRes, ListPageQuery } from "../../request"
import { SerialNumber } from "windingflow-ui/utils/types"
import { SerialNumberCmd } from "./types"

export default {
  list: (params: { name?: string } & ListPageQuery) => request<ListPageRes<SerialNumber>>({ url: "/serialNumbers/page", method: "get", params }),
  save: (data: SerialNumberCmd) => request<void>({ url: "/serialNumbers", method: "post", data }),
  detail: (id: string) => request<SerialNumber>({ url: "/serialNumbers/" + id }),
  delete: (id: string) => request<SerialNumber>({ url: "/serialNumbers/" + id, method: "delete" }),
}
