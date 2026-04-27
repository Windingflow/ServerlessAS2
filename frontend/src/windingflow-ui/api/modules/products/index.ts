import { request, ListPageRes, BaseResponse } from "../../request"
import { Product } from "windingflow-ui/utils/types"
import { ProductPageParam, ProductParam, ProductUpdateCmd, ProductRow, ProductDetail } from "./types"
export default {
  list: (params?: ProductParam) => request<Product[]>({ url: "/products", method: "get", params }),
  page: (params?: ProductPageParam) => request<ListPageRes<ProductRow>>({ url: "/products/page", method: "get", params }),
  save: (data: ProductUpdateCmd, message?: boolean) => request<BaseResponse<string>>({ url: "/products", method: "post", data, message }),
  update: (data: ProductUpdateCmd) => request<BaseResponse<string>>({ url: "/products", method: "patch", data }),
  delete: (id: string) => request<void>({ url: "/products/" + id, method: "delete" }),
  detail: (id: string) => request<ProductDetail>({ url: "/products/" + id, method: "get" }),
  uploadSign: (params: { name: string }) => request({ url: "/api/products/upload-sign", params }),
  fileuUpload: (file: File) => request({ url: "/api/callback/fileupload", method: "get", data: file }),
  importAndUpdate: (data: any) => request({ url: "/api/products/import-and-update", method: "PATCH", data, message: false }),
}
