import { Fields } from "windingflow-ui"

export interface ListDialogOptions {
  title?: string
  width?: string | number
  fields?: Fields
  fetchData: () => Promise<ListItem[]>
  handleClose?: () => void
  handleOk?: (modelRef: Fields, form: Fields) => Promise<boolean | void>
  confirmBtnText?: string
  fullHeight?: boolean
  multi?: boolean
  header?: string
  search?: Search
  selectedIds?: string[]
}

export interface ListItem extends Record<string, any> {
  label: string
  value: any
}
export interface Search {
  placeholder?: string
}
