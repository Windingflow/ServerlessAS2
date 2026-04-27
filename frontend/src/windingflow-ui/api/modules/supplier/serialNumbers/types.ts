export interface CreateSerialNumberCmd {
  batchNumber: string
  customer: string
  productLine: string
  qty: number
  sku: string
  startNumber: string
  week: string
  year: string
}

export interface PartnerQuery {
  name?: string
  type?: string
  sort?: string
}
