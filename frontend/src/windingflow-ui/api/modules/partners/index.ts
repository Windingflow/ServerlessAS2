import { request, ListPageRes, ListPageQuery } from "../../request"
import { PartnersPageParam, PartnerQueryParam, PartnersUpdateCmd, PartnersRow } from "./types"
import { Partner } from "windingflow-ui/utils/types/entities"

export default {
  list: (params?: PartnerQueryParam) => request<Partner[]>({ url: "/partners", method: "get", params }),
  page: (params?: PartnersPageParam & ListPageQuery) => request<ListPageRes<Partner>>({ url: "/partners/page", method: "get", params }),
  save: (data: PartnersUpdateCmd) => request<void>({ url: "/partners", method: "post", data }),
  update: (data: PartnersUpdateCmd) => request<void>({ url: "/partners", method: "patch", data }),
  delete: (id: string) => request<void>({ url: "/partners/" + id, method: "delete" }),
  detail: (id: string) => request<Partner>({ url: "/partners/" + id, method: "get" }),
}
