import { ShallowRef, shallowRef, triggerRef, provide, ref, watch } from "vue"
import { ColumnItem } from "../types"
import { deepClone } from "../../utils/common"

export function useColumnHook(props: any) {
  const filterSchema = ref<any[]>([])
  const columns: ShallowRef<Array<ColumnItem>> = shallowRef([])
  const cs = deepClone(props.columns)
  columns.value = cs
  provide("columns", columns)

  async function initColumn() {
    for (let i = 0; i < columns.value.length; i++) {
      const item = columns.value[i]
      if (item.asyncOptions) {
        item.options = await item.asyncOptions()
      }
    }
    triggerRef(columns)
    setTimeout(() => {
      filterSchema.value = getSchema(columns.value)
    })
  }

  initColumn()

  watch(
    () => props.columns,
    (val) => {
      columns.value = deepClone(props.columns)
      filterSchema.value = []
      initColumn()
    }
  )
  return {
    columns,
    filterSchema,
  }
}
function getSchema(colss: ColumnItem[]): any[] {
  const result: Array<any> = []
  const getFilter = (cols: Array<ColumnItem>) => {
    for (const i in cols) {
      const a = deepClone(cols[i])
      const children = a.children as ColumnItem[]
      if (children && children.length) {
        getFilter(children)
        continue
      }
      if (a.filter) {
        const options = a.filter.options || a.options
        const item: any = deepClone(a.filter) as any
        if (!item.prop) {
          item.prop = a.prop
        }
        // label可能传空字符串
        if (typeof item.label == "undefined") {
          item.label = a.label
        }
        if (!item.options && options) {
          item.options = options
        }
        if (!item.asyncOptions && a.asyncOptions) {
          item.asyncOptions = a.asyncOptions
        }
        result.push(item)
      }
    }
  }
  getFilter(colss)
  return result.sort((a, b) => {
    return (b.sortIndex || 0) - (a.sortIndex || 0)
  })
}
