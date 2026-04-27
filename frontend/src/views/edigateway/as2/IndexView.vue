<template>
  <el-main>
    <CurdTable v-bind="table" ref="tableRef">
      <template #menuLeft>
        <el-button type="primary" link @click="toCreate">+ Create AS2 Instances</el-button>
        <el-button type="primary" link @click="copyEndpoint"
          >Copy Endpoint URI<el-tooltip class="box-item" effect="dark" placement="top-start">
            <template #content>
              <div style="max-width: 500px">a fully qualified URI that provides the connection string to the remote partner for sending AS2 messages. If sending to another OpenAS2 server then the port number must match the value configured in the config.xml file of the remote OpenAS2 server.</div>
            </template>
            <el-icon style="margin-left: 5px"><QuestionFilled /></el-icon> </el-tooltip
        ></el-button>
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
import { ElMessage } from "element-plus"
import { QuestionFilled } from "@element-plus/icons-vue"
const { table, searchParams, tableRef, paramsMap } = useTableHook()
const router = useRouter()
const toCreate = () => {
  router.push("/edigateway/as2Instance/create")
}

const copyEndpoint = async () => {
  const as2ReceiverUrl = import.meta.env.VITE_AS2_RECEIVER_URL
  if (!as2ReceiverUrl) {
    ElMessage.error("AS2 Receiver URL not configured")
    return
  }
  try {
    if (navigator.clipboard && window.isSecureContext) {
      await navigator.clipboard.writeText(as2ReceiverUrl)
      ElMessage.success("Field copied to clipboard")
      return
    }
  } catch {
    // fall back to the legacy copy flow below
  }

  const tempTextArea = document.createElement("textarea")
  tempTextArea.value = as2ReceiverUrl
  document.body.appendChild(tempTextArea)
  tempTextArea.select()
  try {
    document.execCommand("copy")
    ElMessage.success("Field copied to clipboard")
  } catch {
    ElMessage.error("Unable to copy field, please manually copy")
  } finally {
    document.body.removeChild(tempTextArea)
  }
}

const toDetail = (row: any) => {
  router.push("/edigateway/as2Instance/detail?as2Id=" + row.as2Id)
}

const onChange = () => {
  tableRef.value.fetchData()
}
</script>
<style lang="scss" scoped>
</style>
