import { request } from "../../request"
export default {
  sign: (params: { name: string }) => request<void>({ url: "/api/upload/sign", method: "get", params }),
}
