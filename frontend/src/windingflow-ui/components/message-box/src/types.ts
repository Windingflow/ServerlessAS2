export type IType = "success" | "warning" | "error"
export interface MessageBoxOptions {
  type?: IType
  title?: string
  message: string
  confirmBtnText?: string
  confirmBtnProps?: { [key: string]: any }
  cancelBtnText?: string
  cancelBtnProps?: { [key: string]: any }
  confirm?: (() => Promise<boolean | void>) | (() => void)
  onCancel?: () => void
  hiddenFooter?: boolean
  hiddenCancel?: boolean
  onClose?: () => void
}
