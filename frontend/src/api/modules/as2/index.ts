import { request } from "../../request"
import { ListPageQuery, CreateAs2Cmd, UpdateAs2Cmd, DetailQuery } from "./types"

export default {
  page: (params: ListPageQuery) => request({ url: "/as2/page", method: "get", params }),
  create: (data: CreateAs2Cmd) => request({ url: "/as2/add", method: "post", data }),
  detail: (params: DetailQuery) => request({ url: "/as2/", method: "get", params }),
  update: (data: UpdateAs2Cmd) => request({ url: "/as2/", method: "put", data }),
}
