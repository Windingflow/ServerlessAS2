<template>
  <el-main>
    <TableFilter :filter-schema="filterSchema" @search="onSearch" />
    <CurdTable ref="tableRef" v-bind="table">
      <template #status="{ row }">
        <el-tag :type="getStatusType(row.status)">
          {{ getStatusText(row.status) }}
        </el-tag>
      </template>
      <template #operation="{ row }">
        <div>
          <el-button type="primary" link @click="downloadFile(row, 'edi')">Download EDI</el-button>
          <el-button type="primary" link @click="downloadFile(row, 'mdn')">Download MDN</el-button>
          <el-button type="primary" link @click="errorMsg(row)">Error Msg</el-button>
        </div>
      </template>
      <template #pagination>
        <Pagination :list-query="searchParams" :params-map="paramsMap" @on-change="onChange" />
      </template>
    </CurdTable>
  </el-main>
</template>
<script lang="ts" setup>
import { ElMessage } from "element-plus"
import { useTableHook } from "./useTableHook"
import { FormDialog } from "windingflow-ui"
import Pagination from "@/components/Pagination"
import Api from "@/api"

const { table, tableRef, searchParams, paramsMap, statusList, searchQuery, getStatusType, getStatusText } = useTableHook()

const filterSchema = ref([
  { label: "id", type: "input", prop: "id", props: { placeholder: "Search By Id" } },
  { label: "MyAs2Id", type: "input", prop: "myAs2Id", props: { placeholder: "Search By MyAs2Id" } },
  { label: "status", type: "select", prop: "status", options: statusList, props: { clearable: true, filterable: true } },
  { label: "Date", type: "date-picker", prop: "gmtCreate", props: { type: "daterange" } },
])

const onSearch = (query: any) => {
  searchQuery.value = { ...query }
  searchParams.value.page = 1
  tableRef.value.fetchData()
}

const onChange = () => {
  tableRef.value.fetchData()
}

const triggerDownload = async (url: string, filename: string) => {
  try {
    const response = await fetch(url)
    if (!response.ok) {
      throw new Error("Download request failed")
    }
    const blob = await response.blob()
    const blobUrl = URL.createObjectURL(blob)
    const link = document.createElement("a")
    link.href = blobUrl
    link.download = filename
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    URL.revokeObjectURL(blobUrl)
  } catch {
    const link = document.createElement("a")
    link.href = url
    link.download = filename
    link.target = "_blank"
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
  }
}

const downloadFile = async (row: any, name: "edi" | "mdn") => {
  const key = name === "edi" ? row.ediUrl : row.mdnUrl
  if (!key) {
    ElMessage.error(`Unable to download ${name.toUpperCase()} file`)
    return false
  }

  const params = {
    bucketName: row.bucketName,
    key,
  }
  const opt = encodeURIComponent(btoa(JSON.stringify(params)))
  try {
    const resp: any = await Api.tracklog.preSignedUrl({ req: opt })
    const filename = key.split("/").pop() || `${name}-${row.id || Date.now()}`
    await triggerDownload(resp.data, filename)
  } catch {
    ElMessage.error(`Unable to download ${name.toUpperCase()} file`)
  }
}

const errorMsg = (row: any) => {
  FormDialog.show({
    title: "Error Message",
    formSchema: {
      formItem: [
        {
          label: "",
          prop: "desc",
          type: "value",
          value: `<span style="font-size: 16px;">${row.errorMessage}</span>`,
          span: 24,
        },
      ],
    },
  })
}
</script>
