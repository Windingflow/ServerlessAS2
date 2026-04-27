<template>
  <el-main>
    <CurdTable ref="tableRef" v-bind="table">
      <template #menuLeft>
        <el-button type="primary" link @click="toCreate">+ Create Partner</el-button>
      </template>
      <template #as2Id="{ row }">
        <el-button type="primary" link @click="toDetail(row)">{{ row.as2Id }}</el-button>
      </template>
      <template #status="scope">
        <div>
          <div v-if="scope.row.status === 1">On</div>
          <div v-else>Off</div>
        </div>
      </template>
      <template #pagination>
        <Pagination :list-query="searchParams" :params-map="paramsMap" @on-change="onChange" />
      </template>
    </CurdTable>
  </el-main>
</template>
<script lang="ts" setup>
import { useTableHook } from "./useTableHook"
import Pagination from "@/components/Pagination"
const { table, searchParams, tableRef, paramsMap } = useTableHook()
const router = useRouter()

const toCreate = () => {
  router.push("/edigateway/partner/create")
}
const toDetail = (row: any) => {
  router.push("/edigateway/partner/detail?as2Id=" + row.as2Id)
}
const onChange = () => {
  tableRef.value.fetchData()
}
</script>
