import { request, ListPageRes } from "../../request"
import { ShipmentPageParam, CreateShipmentCmd, UpdateShipmentCmd, ShipmentParam, ShipmentPiFilesAddParam, ShipmentPiFilesDelParam } from "./types"
import { Shipment } from "windingflow-ui/utils/types"
import { UpdateRemark } from "../purchases/types"
export default {
  list: (params?: ShipmentParam) => request<Shipment[]>({ url: "/shipments", method: "get", params }),
  page: (params?: ShipmentPageParam) => request<ListPageRes<Shipment>>({ url: "/shipments/page", method: "get", params }),
  save: (data: CreateShipmentCmd) => request<void | { confirm: string; id: string }>({ url: "/shipments", method: "post", data }),
  sendInstruction: (id: string) => request<void>({ url: "/shipments/" + id + "/send-instruction", method: "post" }),
  update: (data: UpdateShipmentCmd) => request<void>({ url: "/shipments", method: "patch", data }),
  detail: (id: string) => request<Shipment>({ url: "/shipments/" + id, method: "get" }),
  delete: (id: string) => request<void>({ url: "/shipments/" + id, method: "delete" }),
  startShipping: (id: string) => request<Shipment>({ url: "/shipments/" + id + "/start-shipping", method: "post" }),
  deliver: (id: string) => request<Shipment>({ url: "/shipments/" + id + "/deliver", method: "post" }),
  checkSn: (data: { sns: string[]; id: string }) => request<{ invalidSns: string[] }>({ url: "/shipments/check-sn", method: "post", data }),
  cancel: (id: string) => request({ url: `/shipments/${id}/cancel`, method: "post" }),
  updateRemark: (data: UpdateRemark) => request({ url: "/shipments/remark", method: "patch", data }),
  requestUpdate: (data: { id: string; reason: string }) => request({ url: "/shipments/request-update", method: "post", data }),
  proformaInvoiceFiles: {
    add: (data?: ShipmentPiFilesAddParam) => request<void>({ url: "/shipments/proforma-invoice-files", method: "post", data }),
    remove: (data?: ShipmentPiFilesDelParam) => request<void>({ url: "/shipments/proforma-invoice-files", method: "delete", data }),
  },
}
