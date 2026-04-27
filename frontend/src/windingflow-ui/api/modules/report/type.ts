export interface InventoryChangeRow {
  appId: string
  sku: string
  newArrivalsCheckIn: number
  returnCheckIn: number
  transferCheckIn: number
  transferCheckOut: number
  scrapCheckOut: number
  orderCheckOut: number
}
