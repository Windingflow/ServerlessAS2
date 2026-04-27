<template>
  <div v-loading="loading" class="table-container">
    <TableFilter v-if="!option.hideFilter && filterSchema.length" ref="filterRef" :filter-schema="filterSchema" :list-query="search" @search="onSearch" @visible-change="onVisibleChange">
      <template #prefix>
        <slot name="filterPrefix"></slot>
      </template>
      <template #suffix>
        <slot name="filterSuffix"></slot>
      </template>
    </TableFilter>
    <div v-if="!option.hideMenu" class="table-control">
      <div class="btn-control">
        <el-button v-if="props.fetchCreate && !option.hideMenuAdd" type="primary" link :icon="Plus" @click="create()">{{ option.MenuAddText ? option.MenuAddText : t("common.opt.create") }}</el-button>
        <slot name="menuLeft"></slot>
      </div>
      <div v-if="$slots.menuRight" class="min-control">
        <slot name="menuRight"></slot>
      </div>
    </div>
    <el-table ref="tableRef" :data="list" scrollbar-always-on highlight-current-row row-key="id" v-bind="{ ...$attrs, ...tableAttrs }" @row-click="onRowClick" @selection-change="selectionChange">
      <slot name="default"></slot>
      <el-table-column v-if="$attrs.index !== undefined" type="index" />
      <el-table-column v-if="$attrs.selection !== undefined && $attrs.selection !== false" width="30" type="selection" v-bind="option.selectionProps" />
      <template v-for="item in columns" :key="item.label">
        <TableColumn :schema="item" :is-slot="!!$slots[item.prop || '']" :is-slot-header="!!$slots[item.prop + 'Header']" :option="props.option">
          <template #default="scope">
            <slot :name="item.prop" :schema-item="item" v-bind="scope"></slot>
          </template>
          <template #header>
            <slot :name="item.prop + 'Header'"></slot>
          </template>
        </TableColumn>
      </template>
      <el-table-column v-if="!option.hideOperation" :label="t('common.opt.operation')" :width="option.operationWidth || '200'" align="left" v-bind="option.operationProps">
        <template #default="scope">
          <slot name="operation" v-bind="scope"></slot>
          <template v-if="!$slots.operationBtn">
            <el-button v-if="!option.hideOperationEdit && props.fetchEdit" type="primary" link :icon="Edit" @click.stop="create(scope.row)">{{ t("common.opt.edit") }}</el-button>
            <el-button v-if="!option.hideOperationDelete && props.fetchRemove" @keyup.prevent.native @keydown.enter.prevent.native type="danger" link :icon="Delete" @click="remove(scope)">{{ t("common.opt.delete") }}</el-button>
          </template>
          <span v-else class="dropdown-item" @click.stop>
            <el-dropdown trigger="click">
              <el-button type="primary" link>
                {{ props.option.operationBtnTitle }}<el-icon class="el-icon--right"><ArrowDown /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <slot name="operationBtn" v-bind="scope"></slot>
                  <el-dropdown-item>
                    <el-button v-if="!option.hideOperationEdit && props.fetchEdit" type="primary" link :icon="Edit" @click.stop="create(scope.row)">{{ t("common.opt.edit") }}</el-button>
                  </el-dropdown-item>
                  <el-dropdown-item>
                    <el-button v-if="!option.hideOperationDelete && props.fetchRemove" type="danger" link :icon="Delete" @click="remove(scope)">{{ t("common.opt.delete") }}</el-button>
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </span>
        </template>
      </el-table-column>
      <template #empty>
        <slot name="empty"></slot>
        <el-empty v-if="!$slots.empty" :image-size="30" />
      </template>
    </el-table>
    <div class="curd-table-page">
      <div class="page-left"><slot name="pageLeft"></slot></div>
      <div class="page-pagination"><slot name="pagination"></slot></div>
      <el-pagination v-if="!$slots.pagination && !option.hidePage" v-model:current-page="listQuery.page" v-model:page-size="listQuery.size" class="pagination" background layout="prev, slot, next" :total="total" v-bind="option.pageProps" @current-change="fetchData" @size-change="fetchData">
        <div class="page-numer">{{ pageFirst }} - {{ pageLast }} / {{ total }}</div>
      </el-pagination>
    </div>
  </div>
</template>
<script lang="ts">
import { defineComponent } from "vue"
export default defineComponent({
  name: "CurdTable",
})
</script>
<script lang="ts" setup>
import { computed, ref, reactive, watch, PropType, Ref } from "vue"
import { Plus, Edit, Delete, ArrowDown } from "@element-plus/icons-vue"
import { ElTable, ElPagination, ElEmpty, ElDropdown, ElDropdownMenu, ElDropdownItem } from "element-plus"
import TableColumn from "./TableColumn.vue"
import { TableFilter } from "windingflow-ui"
import type { Fields } from "windingflow-ui"
import i18n from "windingflow-ui/utils/locales"
import { deepClone } from "../utils/common"
import { ColumnItem, PropOption, TableAttr, FetchDataOpt } from "./types"
import { useColumnHook } from "./hooks/useColumnHook"
import { useOperationHook } from "./hooks/useOperationHook"
const props = defineProps({
  // 表格的数据
  data: {
    type: Array as PropType<Array<any>>,
    default() {
      return []
    },
  },
  // 表格列模型
  columns: {
    type: Array as PropType<Array<ColumnItem>>,
    default() {
      return []
    },
  },
  pageOptions: {
    type: Object,
    default() {
      return {}
    },
  },
  // 调用接口获取数据
  fetchData: {
    type: Function,
    default: null,
  },
  // 自定义创建函数
  fetchCreate: {
    type: Function,
    default: null,
  },
  // 自定义编辑函数
  fetchEdit: {
    type: Function,
    default: null,
  },
  // 自定义删除函数
  fetchRemove: {
    type: Function,
    default: null,
  },
  // 专门配置一些公共的参数
  option: {
    type: Object as PropType<PropOption>,
    default() {
      return {
        hidePage: false, // 是否隐藏分页器
        selectionProps: null,
        downloadMod: false,
        pageProps: null,
        emptyText: "",
      }
    },
  },
})
const emits = defineEmits(["selectionChange", "row-click", "visibleChange"])
const list = ref(props.data)
const { t } = i18n.global
watch(
  () => props.data,
  (val) => {
    list.value = val
  },
  { deep: true }
)
const tableAttrs: Ref<TableAttr> = ref()
const listQuery = reactive({
  page: 1,
  size: props.pageOptions.size || 10,
})
const pageFirst = computed(() => {
  return (listQuery.page - 1) * listQuery.size + 1
})
const pageLast = computed(() => {
  const last = listQuery.page * listQuery.size
  return last > total.value ? (listQuery.page - 1) * listQuery.size + list.value.length : last
})
const listTotal = ref(0)
// 调用接口获取数据
const setPageIndex = (pageIndex: number) => {
  listQuery.page = pageIndex
}
const pageOptions = (props.pageOptions && deepClone(props.pageOptions)) || {}
delete pageOptions.size
delete pageOptions.page
const search = reactive<Fields>(pageOptions)
const loading = ref(false)
const fetchData = async (opt?: FetchDataOpt) => {
  if (props.fetchData) {
    if (!(opt && opt.showLoading == false)) {
      loading.value = true
    }
    if (opt && opt.resetPage) {
      listQuery.page = 1
    }
    const optQuery = (opt && opt.query) || {}
    // 外面指定了筛选条件
    for (let i in optQuery) {
      search[i] = optQuery[i]
    }
    const params: Fields = { ...listQuery, ...search }
    const fetchDataRes = await props
      .fetchData({ listQuery: params })
      .catch((e) => console.log(e))
      .finally(() => {
        loading.value = false
      })
    if (fetchDataRes && typeof fetchDataRes.total !== "undefined") {
      listTotal.value = fetchDataRes.total
    }
    if (fetchDataRes && typeof fetchDataRes.list !== "undefined") {
      list.value = fetchDataRes.list
    }
    return fetchDataRes
  }
}
// 总数量由外面决定
const total = computed(() => listTotal.value || (typeof props.pageOptions.total == "undefined" ? props.data.length || 0 : props.pageOptions.total))
// 搜索
const onSearch = (params?: Fields) => {
  if (params) {
    Object.assign(search, params)
  }
  fetchData({ resetPage: true })
}
let hasInit = false
onActivated(() => {
  if (!hasInit) {
    props.option.autoload !== false && fetchData()
  } else {
    hasInit = false
  }
})
if (props.option.autoload !== false) {
  fetchData()
  hasInit = true
}
// 组装columns
const { columns, filterSchema } = useColumnHook(props)
const { create, remove } = useOperationHook(props, columns)
// 行点击事件
const onRowClick = (row: any) => {
  emits("row-click", row)
}
// 多选事件
const selectionChange = (rows: any) => {
  emits("selectionChange", rows)
}
const onVisibleChange = (val: boolean) => {
  emits("visibleChange", val)
}
const tableRef = ref<any>()
const clearSearch = () => {
  for (let i in search) {
    delete search[i]
  }
}
const filterRef = ref()
defineExpose({ fetchData, tableRef, setPageIndex, search, clearSearch, filterRef, list })
</script>
