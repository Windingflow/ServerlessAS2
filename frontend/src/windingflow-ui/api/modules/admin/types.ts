export interface AppParams {
  name?: string
  type?: number
}

export interface App {
  id: string
  name: string
  region: number
  type: number
}

export interface AppItem {
  version: string
  apps: App[]
}
