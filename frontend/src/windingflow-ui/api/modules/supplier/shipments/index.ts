import { request, ListPageRes } from "../../../request"
import { ShipmentPageParam, CreateShipmentCmd, UpdateShipmentCmd, ShipmentPiFilesAddParam, ShipmentPiFilesDelParam } from "./types"
import { Shipment } from "windingflow-ui/utils/types"
export default {
  page: (params?: ShipmentPageParam) => request<ListPageRes<Shipment>>({ url: "/supplier/api/shipments/page", method: "get", params }),
  save: (data: CreateShipmentCmd) => request<void | { confirm: string; id: string }>({ url: "/supplier/api/shipments", method: "post", data }),
  requestInstruction: (id: string) => request<void>({ url: "/supplier/api/shipments/" + id + "/request-instruction", method: "post" }),
  update: (data: UpdateShipmentCmd) => request<void>({ url: "/supplier/api/shipments", method: "patch", data }),
  detail: (id: string) => request<Shipment>({ url: "/supplier/api/shipments/" + id, method: "get" }),
  delete: (id: string) => request<void>({ url: "/supplier/api/shipments/" + id, method: "delete" }),
  requestUpdate: (data: { id: string; reason: string }) => request<void>({ url: "/supplier/api/shipments/request-update", method: "post", data }),
  startShipping: (id: string) => request<Shipment>({ url: "/supplier/api/shipments/" + id + "/start-shipping", method: "post" }),
  deliver: (id: string) => request<void>({ url: "/supplier/api/shipments/" + id + "/deliver", method: "post" }),
  checkSn: (data: { sns: string[]; id: string }) => request<{ invalidSns: string[] }>({ url: "/supplier/api/shipments/check-sn", method: "post", data }),
  list: (params?: ShipmentPageParam) => request<Shipment[]>({ url: "/supplier/api/shipments", method: "get", params }),
  cancel: (id: string) => request({ url: `/supplier/api/shipments/${id}/cancel`, method: "post" }),
  proformaInvoiceFiles: {
    add: (data?: ShipmentPiFilesAddParam) => request<void>({ url: "/supplier/api/shipments/proforma-invoice-files", method: "post", data }),
    remove: (data?: ShipmentPiFilesDelParam) => request<void>({ url: "/supplier/api/shipments/proforma-invoice-files", method: "delete", data }),
  },
}
