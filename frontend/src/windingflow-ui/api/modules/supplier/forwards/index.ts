import { request, ListPageQuery } from "../../../request"
import { PartnersPageParam } from "./types"
import { Partner } from "windingflow-ui/utils/types/entities"

export default {
  list: (params?: PartnersPageParam & ListPageQuery) => request<Partner[]>({ url: "/supplier/api/forwards", method: "get", params }),
}
