export interface CreateUserCmd {
  username: string
  password: string
  nickname: string
  roleId: string
}

interface SignImage {
  path: string
  url?: string
  loading?: boolean
}

export interface UserRow {
  createAt: string
  creatorId: string
  enabled: number
  id: string
  nickname: string
  fullname: string
  roleId: string
  tenantId: string
  username: string
  signImage?: SignImage
}

export interface UpdateUserCmd {
  id: string
  username: string
  nickname: string
  fullname: string
  roleId: string
  tenantId: string
}
