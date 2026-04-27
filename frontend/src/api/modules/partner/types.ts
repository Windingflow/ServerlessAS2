export interface ListPageQuery {
  limit: string
}

export interface CreatePartnerCmd {
  as2Id: string
  as2Alias: string
  email: string
  name: string
  status: number
  [index: string]: any
}

export interface UpdatePartnerCmd {
  as2Id: string
  as2Alias: string
  email: string
  name: string
  status: number
}

export interface DetailQuery {
  as2Id: string
}
