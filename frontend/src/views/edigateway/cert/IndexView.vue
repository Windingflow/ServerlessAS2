<template>
  <el-main>
    <CurdTable ref="tableRef" v-bind="table">
      <template #menuLeft>
        <el-button type="primary" link @click="toCreate">+ Create Cert</el-button>
      </template>
      <template #myAs2Id="{ row }">
        <el-button type="primary" link @click="edit(row)">{{ row.myAs2Id }}</el-button>
      </template>
      <template #actions="{ row }">
        <div class="action-buttons">
          <el-dropdown @command="(command) => handleDownload(command, row)" trigger="click">
            <el-button type="primary" size="small" :loading="downloading">
              Download <el-icon class="el-icon--right"><arrow-down /></el-icon>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="p12-full">
                  <el-icon><Document /></el-icon>
                  Complete KeyStore (.p12)
                </el-dropdown-item>
                <el-dropdown-item command="p12-single" v-if="row.partnerAlias">
                  <el-icon><Lock /></el-icon>
                  Partner Certificate (.p12)
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </template>
      <template #pagination>
        <Pagination :list-query="searchParams" :params-map="paramsMap" @on-change="onChange" />
      </template>
    </CurdTable>
  </el-main>
</template>
<script lang="ts" setup>
import { ElMessage } from 'element-plus'
import { Document, Lock, ArrowDown } from '@element-plus/icons-vue'
import Pagination from "@/components/Pagination"
import { useTableHook } from "./useTableHook"
import { useCertDownload } from "./composables/useCertDownload"

const { table, tableRef, searchParams, paramsMap } = useTableHook()
const { downloading, downloadP12Certificate } = useCertDownload()
const router = useRouter()

const toCreate = () => {
  router.push("/edigateway/cert/create")
}

const edit = (row: any) => {
  router.push({
    path: "/edigateway/cert/create",
    query: {
      myAs2Id: row.myAs2Id,
      partnerAs2Id: row.partnerAs2Id,
      type: 1,
    },
  })
}

const handleDownload = async (command: string, row: any) => {
  const { myAs2Id, partnerAs2Id, partnerAlias } = row
  
  if (!myAs2Id || !partnerAs2Id) {
    ElMessage.error('Missing required certificate identifiers')
    return
  }

  const baseParams = { myAs2Id, partnerAs2Id }

  try {
    switch (command) {
      case 'p12-full':
        await downloadP12Certificate({ ...baseParams, downloadType: 'full' })
        break
      case 'p12-single':
        if (partnerAlias) {
          await downloadP12Certificate({ 
            ...baseParams, 
            downloadType: 'single',
            alias: partnerAlias
          })
        } else {
          ElMessage.warning('No partner certificate available')
        }
        break
      default:
        ElMessage.warning('Unknown download command')
    }
  } catch (error: any) {
    ElMessage.error(error.message || 'Download failed')
  }
}

const onChange = () => {
  tableRef.value.fetchData()
}
</script>
<style lang="scss" scoped>
.action-buttons {
  display: flex;
  gap: 8px;
  align-items: center;
}

:deep(.el-dropdown-menu__item) {
  display: flex;
  align-items: center;
  gap: 8px;
}

:deep(.el-button--small) {
  padding: 5px 15px;
}
</style>
