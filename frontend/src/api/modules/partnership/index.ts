import { request } from "../../request"
import { ListPageQuery, CreatePartnerShipCmd, UpdatePartnerShipCmd, DetailQuery } from "./types"

export default {
  page: (params: ListPageQuery) => request({ url: "/partnership/page", method: "get", params }),
  create: (data: CreatePartnerShipCmd) => request({ url: "/partnership/add", method: "post", data }),
  detail: (params: DetailQuery) => request({ url: "/partnership/", method: "get", params }),
  update: (data: UpdatePartnerShipCmd) => request({ url: "/partnership/", method: "put", data }),
  schemaList: (params: ListPageQuery) => request({ url: "/schema/page", method: "get", params }),
}
