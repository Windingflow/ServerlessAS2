import { Fields, FormSchema } from "windingflow-ui"

export interface State {
  visible: boolean
  confirmLoading: boolean
}

export interface FormDialogOptions {
  title?: string
  width?: string | number
  fields?: Fields
  formSchema: FormSchema
  handleClose?: () => void
  handleOk?: (modelRef: Fields, form: Fields) => Promise<boolean | void>
  setForm?: (form: Fields) => void
  confirmBtnText?: string
  hiddenOnOk?: boolean
  btns?: BtnItem[]
  fullHeight?: boolean
  bottom?: string
}

export interface BtnItem {
  text: string
  props?: { [key: string]: any }
  click: (item: BtnItem, form: Fields, proxy: any) => void
}
