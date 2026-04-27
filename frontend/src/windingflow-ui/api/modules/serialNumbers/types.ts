export interface SerialNumberQuery {
  name: string
}

export interface SerialNumberCmd {
  batchNumber: string
  customer: string
  productLine: string
  qty: number
  sku: string
  startNumber: string
  week: string
  year: string
}
