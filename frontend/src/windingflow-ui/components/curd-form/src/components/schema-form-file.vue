<template>
  <div class="schema-form-file">
    <el-upload ref="uploadRef" :show-file-list="false" :limit="1" :on-change="uploadChange" :auto-upload="false">
      <div v-loading="model.loading" class="upload-toggle">
        <el-icon v-if="!imgUrl" class="uploader-icon"><Plus /></el-icon>
        <el-image v-if="imgUrl || model.url" :src="model.url || imgUrl" fit="contain" />
        <el-icon v-if="(imgUrl && state.percent === 100) || model.url" class="remove-img" @click.stop="removeImg"><CircleClose /></el-icon>
        <div class="show-tip">{{ t("common.tips.clickFileTips") }}</div>
      </div>
    </el-upload>
    <el-progress v-if="state.loading" :percentage="state.percent" :status="state.percent == 100 ? 'success' : ''" />
  </div>
</template>
<script lang="ts" setup>
import { computed, PropType, Ref } from "vue"
import { Plus, CircleClose } from "@element-plus/icons-vue"
import type { UploadFile, UploadProps } from "element-plus"
import { FormItem, Fields } from "../types"
import Api from "windingflow-ui/api"
import i18n from "windingflow-ui/utils/locales"
import axios from "axios"
const { t } = i18n.global
const props = defineProps({
  formItem: {
    // 表单项
    type: Object as PropType<FormItem>,
    default: () => ({}),
  },
  props: {
    type: Object as PropType<Fields>,
    default: () => ({}),
  },
  eventObject: {
    type: Object as PropType<Fields>,
    default: () => ({}),
  },
  modelValue: {
    type: Object as PropType<{ path: string; url?: string; loading?: boolean }>,
    default: () => ({}),
  }, // 表单项值
})
const emit = defineEmits(["update:modelValue"])
const model = computed({
  get: () => {
    return props.modelValue
  },
  set: (val) => emit("update:modelValue", val),
})

const uploadRef: Ref = ref(null)
const state = reactive({
  loading: false,
  percent: 0,
})
const imgUrl = ref((model.value && model.value.url) || "")
const getSignList = (file: UploadFile) => {
  state.loading = true
  model.value = { ...model.value, loading: true }
  Api.upload
    .sign({ name: file.name })
    .then((res: any) => {
      let formData = new FormData() as any
      Object.keys(res.data).forEach((key) => {
        formData.append(key, res.data[key])
      })
      formData.delete("host")
      formData.append("file", file.raw)
      axios({
        method: "post",
        url: res.data.host,
        data: formData,
        onUploadProgress: (e) => {
          state.percent = +((e.loaded / e.total) * 100).toFixed(0)
        },
      })
        .then(() => {
          // imgUrl.value = res.data.host + "/" + res.data.key
          model.value = { path: res.data.key, loading: false }
          // model.value = { path: res.data.key }
        })
        .catch((err) => {
          model.value = { ...model.value, loading: false }
        })
    })
    .catch(() => {
      model.value.loading = false
    })
}

const removeImg = () => {
  imgUrl.value = ""
  model.value = { path: "" }
  state.percent = 0
  state.loading = false
}

const uploadChange: UploadProps["onChange"] = (uploadFile) => {
  getSignList(uploadFile)
  const reader = new FileReader()
  reader.onload = (re) => {
    imgUrl.value = String(re.target?.result) || ""
  }
  uploadFile.raw && reader.readAsDataURL(uploadFile.raw)
  uploadRef.value.clearFiles()
}
</script>
<style lang="scss" scoped>
.upload-toggle {
  position: relative;
  .el-image {
    width: 100%;
    height: 100%;
    // &:hover {
    //   &::after {
    //     content: t("common.tips.clickFileTips");
    //     position: absolute;
    //     display: block;
    //     font-weight: 600;
    //     font-size: 12px;
    //     top: 80%;
    //     left: 0;
    //     width: 100%;
    //     background-color: #111;
    //     text-align: center;
    //     color: #fff;
    //     opacity: 1;
    //   }
    // }
  }
  .show-tip {
    position: absolute;
    display: none;
    font-weight: 600;
    font-size: 12px;
    top: 80%;
    left: 0;
    width: 100%;
    background-color: #111;
    text-align: center;
    color: #fff;
    opacity: 1;
  }
  &:hover {
    .show-tip {
      display: block;
    }
  }
  .remove-img {
    position: absolute;
    right: 5px;
    top: 5px;
    font-size: 20px;
    color: #f11;
  }
}
</style>
