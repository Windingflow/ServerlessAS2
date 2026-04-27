export interface OptionItem {
  label: string
  value: string | number | boolean
  disabled?: boolean
  type?: string
  icon?: any
  hit?: boolean
  color?: string
  size?: "large" | "default" | "small"
  effect?: "dark" | "light" | "plain"
  round?: boolean
  border?: boolean
  className?: string
  iconClass?: string | string[]
  single?: boolean
}
