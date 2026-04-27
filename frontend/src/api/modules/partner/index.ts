import { request } from "../../request"
import { ListPageQuery, CreatePartnerCmd, UpdatePartnerCmd, DetailQuery } from "./types"

export default {
  page: (params: ListPageQuery) => request({ url: "/partner/page", method: "get", params }),
  create: (data: CreatePartnerCmd) => request({ url: "/partner/add", method: "post", data }),
  detail: (params: DetailQuery) => request({ url: "/partner/", method: "get", params }),
  update: (data: UpdatePartnerCmd) => request({ url: "/partner/", method: "put", data }),
}
