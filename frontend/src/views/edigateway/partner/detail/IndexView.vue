<template>
  <DetailHeader v-loading="loading" :title="title">
    <template #right>
      <el-button type="primary" link @click="save">Save</el-button>
    </template>
  </DetailHeader>
  <el-main>
    <div v-loading="loading" class="white-box">
      <CurdForm ref="curdFormRef" v-model="form" :form-schema="formSchema" gutter="15"></CurdForm>
    </div>
    <div class="white-box">
      <div class="box-title">Related Partnership</div>
      <CurdTable v-bind="table">
        <template #partnerAs2Id="{ row }">
          <el-button type="primary" link @click="edit(row)">{{ row.partnerAs2Id }}</el-button>
        </template>
      </CurdTable>
    </div>
  </el-main>
</template>
<script lang="ts" setup>
import { DetailHeader } from "windingflow-ui/components/layout"
import Api from "@/api"
import { useDetailHook } from "./useDetailHook"
import { ElMessage } from "element-plus"
const { form, formSchema, table, loading, getData } = useDetailHook()
const router = useRouter()
getData()

const title = computed(() => {
  return form.value.uid ? "Edit Partner" : "Create Partner"
})

const save = () => {
  Api.partner.update(form.value).then(() => {
    ElMessage.success("Save Successful")
  })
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
<style lang="scss" scoped>
.white-box {
  background: var(--el-bg-color);
  border-radius: 24px;
  padding: 24px 32px;
  .box-title {
    font-size: 20px;
    font-weight: 700;
    padding-bottom: 20px;
  }
  .add-partnership {
    float: right;
  }
  + .white-box {
    margin-top: 32px;
  }
}
</style>
