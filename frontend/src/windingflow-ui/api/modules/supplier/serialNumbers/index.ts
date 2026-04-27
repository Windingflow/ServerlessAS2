import { request, ListPageQuery, ListPageRes } from "../../../request"
import { CreateSerialNumberCmd, PartnerQuery } from "./types"
import { SerialNumber } from "windingflow-ui/utils/types"
export default {
  save: (data: CreateSerialNumberCmd) => request({ url: "/supplier/api/serial-numbers", method: "post", data }),
  list: (params: PartnerQuery & ListPageQuery) => request<ListPageRes<SerialNumber[]>>({ url: "/supplier/api/serial-numbers/page", method: "get", params }),
  detail: (id: string) => request<SerialNumber>({ url: "/supplier/api/serial-numbers/" + id, method: "get" }),
  delete: (id: string) => request<void>({ url: "/supplier/api/serial-numbers/" + id, method: "delete" }),
}
