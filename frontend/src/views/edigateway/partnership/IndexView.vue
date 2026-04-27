<template>
  <el-main>
    <CurdTable ref="tableRef" v-bind="table">
      <template #myAs2Id="{ row }">
        <el-button type="primary" link @click="edit(row)">{{ row.myAs2Id }}</el-button>
      </template>
      <template #pagination>
        <Pagination :list-query="searchParams" :params-map="paramsMap" @on-change="onChange" />
      </template>
    </CurdTable>
  </el-main>
</template>
<script lang="ts" setup>
import Pagination from "@/components/Pagination"
import { useTableHook } from "./useTableHook"
const router = useRouter()
const { table, tableRef, searchParams, paramsMap } = useTableHook()

const onChange = () => {
  tableRef.value.fetchData()
}

const edit = (row) => {
  router.push({
    path: "/edigateway/partnership/detail",
    query: {
      myAs2Id: row.myAs2Id,
      partnerAs2Id: row.partnerAs2Id,
    },
  })
}
</script>
