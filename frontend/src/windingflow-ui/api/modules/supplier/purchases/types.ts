interface SupplierSign {
  path: string
}

export interface AcceptPurchaseCmd {
  id: string
  accept: number
  supplierSign?: SupplierSign
  rejectReason?: string
}

export interface SupplierPurchaseQuery {
  market?: string
  status?: number | string
  supplierId?: string
}
