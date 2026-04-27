import { request } from "../../request"
import { Sign } from "../../../types"
export default {
  detail: (id: string) => request<any[]>({ url: "/api/oplogs/" + id, method: "get" }),
}
