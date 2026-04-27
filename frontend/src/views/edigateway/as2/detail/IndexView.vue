<template>
  <DetailHeader v-loading="loading" :title="title">
    <template #right>
      <el-button type="primary" size="large" link round :icon="IconSave" @click="save">{{ $t("common.save") }}</el-button>
    </template>
  </DetailHeader>
  <el-main>
    <div v-loading="loading" class="white-box">
      <CurdForm ref="curdFormRef" v-model="form" :form-schema="formSchema" gutter="15"></CurdForm>
    </div>
    <div class="white-box">
      <div class="box-title">
        Related Partnership
        <el-button class="add-partnership" type="primary" link :icon="Plus" @click="addPartnerShip"></el-button>
      </div>
      <CurdTable v-bind="table">
        <template #myAs2Id="{ row }">
          <el-button type="primary" link @click="edit(row)">{{ row.myAs2Id }}</el-button>
        </template>
      </CurdTable>
    </div>
  </el-main>
</template>
<script lang="ts" setup>
import { DetailHeader } from "windingflow-ui/components/layout"
import { Plus } from "@element-plus/icons-vue"
import { useDetailHook } from "./useDetailHook"
import { ElMessage } from "element-plus"
import { IconSave } from "windingflow-ui/components/icons-vue"
import Api from "@/api"
const { form, formSchema, table, getData, loading } = useDetailHook()
const router = useRouter()
const route = useRoute()

getData()
const title = computed(() => {
  return form.value.uid ? "Edit AS2" : "Create AS2"
})
const addPartnerShip = () => {
  router.push("/edigateway/partnership/create?myAs2Id=" + route.query.as2Id)
}
const save = () => {
  Api.as2.update(form.value).then(() => {
    ElMessage.success("Save Successful")
  })
}
const edit = (row) => {
  console.log(row, "row")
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
