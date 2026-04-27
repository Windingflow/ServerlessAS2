<template>
  <el-dialog v-if="visible" v-model="visible" title="Select Schema" width="600" :before-close="close" :custom-class="'form-dialog-full-height'">
    <div class="schema-main">
      <el-input v-model="code" class="input-code" placeholder="please input code">
        <template #append>
          <el-button :icon="Search" @click="search" />
        </template>
      </el-input>
      <CurdTable v-bind="table" ref="tableRef">
        <template #operation="{ row }">
          <el-button type="primary" link @click="select(row)">Select</el-button>
        </template>
      </CurdTable>
    </div>
  </el-dialog>
</template>
<script lang="ts" setup>
import { ColumnItem, CurdTableProps } from "windingflow-ui"
import { Search } from "@element-plus/icons-vue"
import Api from "@/api"
import { PropType } from "vue"

export interface SchemaListItem {
  code: string
  name: string
  partnerId: string
}

const props = defineProps({
  schemaList: {
    type: Array as PropType<SchemaListItem[]>,
    default: () => {
      return []
    },
  },
})

const emits = defineEmits(["update:schemaList"])

const model = computed({
  get: () => props.schemaList,
  set: (val) => emits("update:schemaList", val),
})

const code = ref("")
const visible = ref(false)
const tableRef = ref()

const table = ref<CurdTableProps<any>>({
  columns: getColumns(),
  data: [],
  option: { hideOperation: true, hideMenuAdd: true, hidePage: true },
  fetchData: () => {
    return new Promise(async (resolve, reject) => {
      const params = {
        limit: 10,
        code: code.value,
      }
      if (!code.value) {
        resolve({
          list: [],
        })
        return false
      }
      const opt = encodeURIComponent(btoa(JSON.stringify(params)))
      Api.partnership
        .schemaList({ req: opt })
        .then((resp: any) => {
          resolve({
            list: resp.data.records,
          })
        })
        .catch((err: any) => {
          table.value.data = []
          reject(err)
        })
    })
  },
})
function getColumns(): ColumnItem<any>[] {
  return [
    { label: "Code", prop: "code" },
    { label: "Name", prop: "name" },
    { label: "PartnerId", prop: "partnerId" },
    { label: "Operation", prop: "operation" },
  ]
}

const search = async () => {
  tableRef.value.fetchData()
}

const select = (row: any) => {
  if (!model.value?.find((item) => item.name == row.name && item.code == row.code)) {
    model.value.push(row)
  }
  close()
}

const open = () => {
  visible.value = true
}

const close = () => {
  visible.value = false
}

defineExpose({ open, select })
</script>
<style lang="scss" scoped>
.schema-main {
  .input-code {
    margin-bottom: 20px;
  }
}
</style>
