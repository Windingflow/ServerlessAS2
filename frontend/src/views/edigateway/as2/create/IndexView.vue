<template>
  <DetailHeader :title="title">
    <template #right>
      <el-button type="primary" link @click="save">Save</el-button>
    </template>
  </DetailHeader>
  <el-main>
    <div class="white-box">
      <CurdForm ref="curdFormRef" v-model="form" :form-schema="formSchema" gutter="15"></CurdForm>
    </div>
  </el-main>
</template>
<script setup lang="ts">
import { DetailHeader } from "windingflow-ui/components/layout"
import { useFormHook } from "./useFormHook"
import Api from "@/api"
import { ElMessage } from "element-plus"
const { form, formSchema, curdFormRef } = useFormHook()
const router = useRouter()
const save = () => {
  curdFormRef.value.validate((valid) => {
    if (!valid) return false
    Api.as2.create(form.value).then(() => {
      ElMessage.success("Save Successful")
      router.back()
    })
  })
}
const title = "Create AS2"
</script>
<style lang="scss" scoped>
.white-box {
  background: var(--el-bg-color);
  border-radius: 24px;
  padding: 24px 32px;
}
</style>
