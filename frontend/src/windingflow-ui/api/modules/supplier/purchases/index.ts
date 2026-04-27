import { request, ListPageQuery, ListPageRes } from "../../../request"
import { AcceptPurchaseCmd, SupplierPurchaseQuery } from "./types"
import { Purchase } from "windingflow-ui/utils/types"
export default {
  accept: (data: AcceptPurchaseCmd) => request({ url: "/supplier/api/purchases", method: "post", data }),
  page: (params: SupplierPurchaseQuery & ListPageQuery) => request<ListPageRes<Purchase>>({ url: "/supplier/api/purchases/page", method: "get", params }),
  detail: (id: string) => request<Purchase>({ url: "/supplier/api/purchases/" + id, method: "get" }),
  list: (params?: SupplierPurchaseQuery) => request<Purchase[]>({ url: "/supplier/api/purchases", method: "get", params }),
}
