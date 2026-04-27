// import { ParamsItemProps, AsyncOptionsParams } from "../../TableFilter"
import { FormItem as FormItemType, Fields } from "windingflow-ui"
import { TableProps } from "element-plus/es/components/table/src/table/defaults"
import { TableColumnCtx } from "element-plus/es/components/table/src/table-column/defaults"
import { OptionItem } from "windingflow-ui"
export type CurdTableFetchData = ({ listQuery }: FeachDataParam) => Promise<{ total?: number; list?: T[] } | void>
export interface CurdTableProps<T = any> extends Partial<TableProps<T>> {
  data: T[]
  columns?: ColumnItem<T>[]
  pageOptions?: { pageIndex?: number; pageSize?: number; total?: number } & Fields
  option?: PropOption
  fetchData?: CurdTableFetchData
  fetchCreate?: (model: Fields) => Promise<void | false>
  fetchEdit?: (row: T) => Promise<void>
  fetchRemove?: (row: T) => Promise<void>
  selection?: boolean
}
export type ColumnItem<T = any> = Partial<TableColumnCtx<T>> & ColumnItemCtx<T>
export interface ColumnItemCtx<T> {
  prop: string
  label: string
  hidden?: boolean
  neverShow?: boolean // 表示不在列控制器里
  children?: Array<ColumnItem> // 暂时不支持
  options?: Array<OptionItem> //数据字典
  asyncOptions?: () => Promise<OptionItem[]>
  form?: FormItemType | ((formItem: any, row: any) => FormItemType)
  filter?: ColumnItemFilter
  detail?: ColumnItemDetail
  html?: boolean
  //继承自el-table-column属性
  minWidth?: number
  width?: number
  showOverflowTooltip?: boolean
  align?: string
  fixed?: string
  formatter?: (row: T) => string
  value?: any
  className?: string
}
export interface PropOption {
  operationWidth?: number
  operationBtnTitle?: string
  hideMenu?: boolean // 是否隐藏右侧工具菜单
  hideMenuAdd?: boolean // 是否隐藏菜单中添加按钮
  MenuAddText?: string //添加按钮的自定义文本
  hideMenuRight?: boolean // 是否隐藏菜单右侧
  hideOperation?: boolean // 是否隐藏操作列
  hideOperationEdit?: boolean // 是否隐藏操作列中的编辑按钮
  hideOperationDetail?: boolean // 是否隐藏操作列中的详情按钮
  hideOperationDelete?: boolean // 是否隐藏操作列中的删除按钮
  hidePage?: boolean // 是否隐藏分页器
  hideFilter?: boolean
  excelTitle?: string //导出表格的文件名
  selectionProps?: Fields //type=selection 的列属性
  downloadMod?: boolean | { excludes?: string[] }
  pageProps?: Fields
  autoload?: boolean
  operationProps?: Record<string, any>
}
export interface ColumnItemFilter {
  inner?: boolean
  type?: string
  label?: string
  prop?: string
  options?: Array<OptionItem>
  tableKey?: Array<string>
  asyncOptions?: () => Promise<any>
  sortIndex?: number
  in?: boolean
  props?: FormItemProps
  // eventObject?: EventObject
  filter?: boolean
}
export interface ColumnItemDetail {
  label?: string
  span?: number
  value?: any
}

export interface TableAttr {
  size?: string
}
export interface FormItemProps {
  [key: string]: any
}
export interface ListQuery {
  pageIndex: number
  pageSize: number
  [key: string]: any
}

export interface FeachDataParam {
  listQuery: ListQuery
}

export interface FetchDataOpt {
  showLoading?: boolean
  query?: Fields
  resetPage: boolean
}
/**
 * Make all properties in T optional
 */
type Partial<T> = {
  [P in keyof T]?: T[P]
}
