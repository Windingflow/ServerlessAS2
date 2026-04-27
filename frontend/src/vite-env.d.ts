/// <reference types="vite/client" />

interface ImportMetaEnv {
  readonly VITE_SERVER_URL: string
  readonly VITE_AUTH_SERVER: string
  readonly VITE_CLIENT_ID: string
  readonly VITE_REGION: string
  readonly VITE_APP: string
}
interface ImportMeta {
  readonly env: ImportMetaEnv
}
