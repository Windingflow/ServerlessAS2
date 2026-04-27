import { ShipBy, Address, ShipmentItem, ObjectFile, ObjectFileAttachDto, UserInfo, DeliveryToInfo } from "windingflow-ui/utils/types"
export interface ShipmentPageParam {
  status?: number
  supplierId?: string
}

export interface ShipmentParam {
  supplierId?: string
  partnerType?: string
  status?: string
  type?: string
  purchaseNo?: string
  packageType?: string
  combinable?: number
  deliveryToId?: string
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
  deliveryTo: DeliveryToInfo
  portOfLoading: string
  portOfDestination: string
  etd: string
  eta: string
  ata: string
  crd: string
  items: ShipmentItem[]
  attachments: ObjectFileAttachDto[]
  remark: string
  confirm: string
  subscribers: UserInfo[]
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
  deliveryTo: DeliveryToInfo
  portOfLoading: string
  portOfDestination: string
  etd: string
  eta: string
  ata: string
  items: ShipmentItem[]
  attachments: ObjectFileAttachDto[]
  subscribers: UserInfo[]
  remark: string
  confirm?: string
}

export interface ShipmentRow {
  id: string
  no: string
  /**
   * Draft(1), RequestInstruction(2), Confirmed(3), Shipping(4), Delivered(5);
   */
  status: number
  supplierId: string
  shipBy: ShipBy
  destination: string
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
  attachments: ObjectFile[]
  remark: string
  appId: string
  tenantId: string
  creatorId: string
  createAt: string
  updateAt: string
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
