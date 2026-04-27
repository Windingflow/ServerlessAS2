import { Market, ProductType } from "../../../types/enums"
import { Product, ProductPrice } from "../../../types/entities"
export interface ProductPageParam {
  name?: string
}

export interface ProductParam {
  name?: string
  sku?: string
  supplierId?: string
}

export interface UnitCost {
  amount: string | number
  unit: string
  exRate: string | number
  exAmount: string | number
  exUnit: string
}

export interface CreateProductPriceCmd {
  supplierId: string
  unitCost: UnitCost
  qty: number
  effectiveDate: string | number
  archiveDate: string | number
}

export interface NumberUnit {
  unit: string
  val: number
}

export interface Suppliers {
  id: string
  name: string
}
export interface ProductUpdateCmd {
  id?: string
  sku: string
  name: string
  supplierIds: string[] | undefined
  type: number
  length: NumberUnit
  width: NumberUnit
  height: NumberUnit
  weight: NumberUnit
  image?: Image
  markets: string[]
  remark?: string
  productPrices?: CreateProductPriceCmd[]
  suppliers?: Suppliers[]
}

export interface Image {
  path: string
  url?: string
}

export interface ProductCreateCmd {
  sku: string
  name: string
  supplierIds: string
  type: number
  length: number
  width: number
  height: number
  weight: number
  cost: number
  market: string[]
  remark?: string
  productPrices: CreateProductPriceCmd[]
}
export interface ProductRow extends Product {
  appId: string
  tenantId: string
  ownerId: string
  createAt: string
  updateAt: string
}
export interface ProductDetail {
  product: Product
  productPrices: ProductPrice[]
}
