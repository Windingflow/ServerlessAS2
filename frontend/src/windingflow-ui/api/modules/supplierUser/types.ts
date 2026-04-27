export interface SupplierUserQuery {
  supplierId: string
  username?: string
}

export interface CreateSupplierUserCmd {
  supplierId: string
  username: string
  password: string
}

export interface UpdateSupplierUserCmd {
  id: string
  supplierId: string
  username: string
}

export interface EnableSupplierUserCmd {
  id: string
  enabled: number
}

export interface ChangeSupplierUserPwdCmd {
  id: string
  password: string
}
