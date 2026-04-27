export interface ListPageQuery {
  limit: string
}

export interface CreateAs2Cmd {
  as2Id: string
  as2Alias: string
  email: string
  name: string
  status: number
  [index: string]: any
}

export interface UpdateAs2Cmd {
  as2Id: string
  as2Alias: string
  email: string
  name: string
  status: number
}

export interface DetailQuery {
  as2Id: string
}

export interface As2Row {
  appId: string
  as2Alias: string
  as2Id: string
  email: string
  name: string
  status: number
  tenantId: string
}
