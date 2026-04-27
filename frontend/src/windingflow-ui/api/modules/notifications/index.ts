import { request, ListPageRes, ListPageQuery } from "../../request"
import { NotifyRes, NotifyParam } from "./types"

export default {
  plan: {
    detail: () => request<NotifyRes>({ url: "/notifications/plan", method: "get" }),
    save: (data: NotifyParam) => request<NotifyRes>({ url: "/notifications/plan", method: "post", data }),
  },
  purchase: {
    detail: () => request<NotifyRes>({ url: "/notifications/purchase", method: "get" }),
    save: (data: NotifyParam) => request<NotifyRes>({ url: "/notifications/purchase", method: "post", data }),
  },
  shipment: {
    detail: () => request<NotifyRes>({ url: "/notifications/shipment", method: "get" }),
    save: (data: NotifyParam) => request<NotifyRes>({ url: "/notifications/shipment", method: "post", data }),
  },
  invoice: {
    detail: () => request<NotifyRes>({ url: "/notifications/invoice", method: "get" }),
    save: (data: NotifyParam) => request<NotifyRes>({ url: "/notifications/invoice", method: "post", data }),
  },
  payment: {
    detail: () => request<NotifyRes>({ url: "/notifications/payment", method: "get" }),
    save: (data: NotifyParam) => request<NotifyRes>({ url: "/notifications/payment", method: "post", data }),
  },
  product: {
    detail: () => request<NotifyRes>({ url: "/notifications/product", method: "get" }),
    save: (data: NotifyParam) => request<NotifyRes>({ url: "/notifications/product", method: "post", data }),
  },
}
