import { request } from "../../request"
export default {
  findNowInventory: (data: { tenantId: string }) => request<any>({ url: "/report/findNowInventory", method: "post", data }),
  findInventoryChange: (data: { tenantId: string }) => request<any>({ url: "/report/findInventoryChange", method: "post", data }),
}
