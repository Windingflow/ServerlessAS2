import { ShipBy, Address, ShipmentItem, ObjectFileAttachDto } from "windingflow-ui/utils/types"
export interface ShipmentPageParam {
  status?: number | string
}

export interface CreateShipmentCmd {
  supplierId: string
  shipBy: ShipBy
  /**
   * 目的地仓库，仓库名称+region(US)
   */
  destination: string
  /**
   * 货代，负责安排物流的柜子的服务商
   */
  forwarderId: string
  containerType: number // TODO
  containerNo: string
  blNo: string
  sealNo: string
  pickup: Address
  deliveryTo: Address
  portOfLoading: string
  portOfDestination: string
  etd: string
  eta: string
  ata: string
  items: ShipmentItem[]
  attachments: ObjectFileAttachDto[]
  remark: string
  confirm: string
  [key: string]: any
}
export interface UpdateShipmentCmd {
  id: string
  supplierId: string
  shipBy: ShipBy
  /**
   * 目的地仓库，仓库名称+region(US)
   */
  destination: string
  /**
   * 货代，负责安排物流的柜子的服务商
   */
  forwarderId: string
  containerType: number // TODO
  containerNo: string
  blNo: string
  sealNo: string
  pickup: Address
  deliveryTo: Address
  portOfLoading: string
  portOfDestination: string
  etd: string
  eta: string
  ata: string
  items: ShipmentItem[]
  attachments: ObjectFileAttachDto[]
  remark: string
  confirm?: string
}
export interface ShipmentPiFilesAddParam {
  id: string
  piFiles: { name: string; path: string }[]
}
export interface ShipmentPiFilesDelParam {
  id: string
  piFileIds: string[]
  supplierDelete: number // 0,1
}
