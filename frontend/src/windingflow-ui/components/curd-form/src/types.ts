import { FormRules, FormItemRule } from "element-plus"
import { defineComponent, PropType } from "vue"
export interface FormSchema {
  formItem: Array<FormItem>
  labelWidth?: string | number
  rules?: FormRules | ((formModel: Fields, formItem?: FormItem) => FormRules)
  gutter?: number
  labelPosition?: "left" | "right" | "center"
}
export interface FormItem {
  prop?: string
  label?: string
  type?: typeEmun | ReturnType<typeof defineComponent>
  value?: any
  eventObject?: EventObject
  options?: Array<FormOptionItem>
  auto?: boolean
  asyncOptions?: AsyncOptions
  asyncValue?: (modelRef: Fields, formItem: FormItem) => Promise<string | number | boolean>
  loading?: boolean
  hidden?: boolean | ((model: Fields) => boolean)
  rules?: FormItemRule[]
  props?: FormItemPropObject | ((formModel: Fields, formItem: FormItem) => void)
  formItemProps?: FormItemPropObject | ((formModel: Fields, formItem: FormItem) => void)
  labelWidth?: string | number
  span?: number
  disabled?: boolean
  tooltip?: string
  noColon?: boolean
}
type typeEmun = "input" | "select" | "radio" | "checkbox" | "input-number" | "switch" | "file" | "date-picker" | "color-picker" | "value"
export interface FormItemPropObject {
  [key: string]: any
}
export type AsyncOptions = (modelRef: Fields, formItem: FormItem) => Promise<Array<FormOptionItem>>

export interface Fields {
  [key: string]: any
}
type EventObjectFn = (formModel: Fields, formItem: FormItem, proxy: any) => void
interface EventObject {
  change?: EventObjectFn
  optionLoaded?: EventObjectFn
  [key: string]: EventObjectFn | undefined
}
export interface FormOptionItem {
  label: string
  value: string | number | boolean
  disabled?: boolean
  tooltip?: string | ((formModel: Fields, formItem: FormItem) => string)
  [key: string]: any
}
export const CurdFormItemProps = {
  formItem: {
    // 表单项
    type: Object as PropType<FormItem>,
    default: () => ({}),
  },
  formModel: {
    type: Object as PropType<Fields>,
    default: () => ({}),
  },
  props: {
    type: Object as PropType<Fields>,
    default: () => ({}),
  },
  eventObject: {
    type: Object as PropType<Fields>,
    default: () => ({}),
  },
  modelValue: {
    type: [String, Number, Boolean],
    default: "",
  }, // 表单项值
}
