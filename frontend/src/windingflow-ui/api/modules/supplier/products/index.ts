import { request } from "../../../request"
import { ProductParam } from "./types"
import { Product } from "windingflow-ui/utils/types"

export default {
  list: (params?: ProductParam) => request<Product[]>({ url: "/supplier/api/products", method: "get", params }),
  page: (params?: ProductParam) => request<Product[]>({ url: "/supplier/api/products/page", method: "get", params }),
  detail: (id: string) => request({ url: "/supplier/api/products/" + id, method: "get" }),
  update: (data: any) => request({ url: "/supplier/api/products", method: "patch", data }),
  create: (data: any) => request({ url: "/supplier/api/products", method: "post", data }),
}
