import { ref, Ref, unref } from "vue"
import { setLayoutStyle } from "../utils"

const globalSetting: Ref<SettingConfig> = ref({ routes: [], layout: "classic", title: "", logo: "" } as SettingConfig)

export function useSetting() {
  return globalSetting
}

export const provideSetting = (config: any) => {
  const oldConfig = useSetting()
  const cfg = (config && unref(config)) || {}
  if (!oldConfig?.value) return cfg

  const a = mergeConfig(oldConfig.value, cfg)
  globalSetting.value = a
  setLayoutStyle(globalSetting.value)
  return
}
const mergeConfig = (a: any, b: any): any => {
  const keys = [...new Set([...Object.keys(a), ...Object.keys(b)])]
  const obj: Record<string, any> = {}
  for (const key of keys) {
    obj[key] = b[key] ?? a[key]
  }
  return obj
}

export interface SettingConfig {
  layout: "vertical" | "classic" | "transverse" | "columns" | "comprehensive"
  routes: RouteItem[]
  theme?: "dark" | "light"
  title: string
  logo: string
  themeColor?: Partial<ThemeColor>
}

export interface RouteItem {
  path: string
  name: string
  icon?: string
  fullPath?: string
  title?: string
  children?: RouteItem[]
}

export interface TabItem {
  path: string
  name: string
}

export interface ThemeColor extends Record<string, string> {
  colorPrimary: string
  headerBg: string
  headerColor: string
  asideBg: string
  asideColor: string
}
