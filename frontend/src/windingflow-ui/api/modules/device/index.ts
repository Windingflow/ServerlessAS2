import { request } from "../../request"
import { DeviceRow } from "./types"
export default {
  list: () => request<DeviceRow[]>({ url: "/deviceManagement/list", method: "get" }),
}
