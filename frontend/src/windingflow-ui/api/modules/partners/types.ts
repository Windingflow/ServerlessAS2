import { Address, PayTerm, Partner } from "../../../utils/types"
export interface PartnersPageParam {
  name?: string
  /**
   * supplier: 0, forwarder: 1
   */
  type?: number
}
export interface PartnersCreateCmd {
  name: string
  address: Address
  payTerm: PayTerm
  tel: string
  email: string
  fax: string
  remark: string
  type: number
}

export interface PartnersUpdateCmd {
  id?: string
  name: string
  address: Address
  payTerm: PayTerm
  tel: string
  email: string
  emailcc: string
  fax: string
  remark: string
  type: number
}
export interface PartnersRow extends Partner {
  appId: string
  tenantId: string
  ownerId: string
  createAt: string
  updateAt: string
}

export interface PartnerListItem {
  label: string
  value: string
  // model: string
}

export interface PartnerQueryParam {
  name?: string
  type?: number
}
