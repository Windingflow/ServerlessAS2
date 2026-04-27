import { request } from "../../../request"
export default {
  detail: (id: string) => request<any[]>({ url: "/supplier/api/oplogs/" + id, method: "get" }),
}
