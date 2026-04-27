export interface ListParam {
  name?: string
  type: number
}
export interface CreateCmd {
  city: string
  country: string
  name: string
  phone: string
  state: string
  street1: string
  street2: string
  warehouseId?: string
  warehouse?: {
    id: string
    name: string
    region: number
  }
  zip: string
}
export interface UpdateCmd {
  city: string
  country: string
  name: string
  phone: string
  state: string
  street1: string
  street2: string
  warehouse?: {
    id: string
    name: string
    region: number
  }
  zip: string
  id: string
}
