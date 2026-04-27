<template>
  <el-select-v2 v-if="!formItem.loading" v-model="model" style="width: 100%" :loading="formItem.loading" :disabled="formItem.loading" :options="formItem.options || []" v-bind="props" v-on="eventObject"></el-select-v2>
  <el-icon v-else class="is-loading"><Loading /></el-icon>
</template>
<script lang="ts">
import { defineComponent, computed, PropType } from "vue"
import { FormItem, Fields } from "../types"
import i18n from "windingflow-ui/utils/locales"
import { Loading } from "@element-plus/icons-vue"

export default defineComponent({
  name: "SchemaFormSelectV2",
  components: { Loading },
  props: {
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
      type: [String, Number, Boolean],
      default: "",
    }, // 表单项值
  },
  emits: ["update:modelValue"],
  setup(props, { emit }) {
    const model = computed({
      get: () => props.modelValue,
      set: (val) => emit("update:modelValue", val),
    })
    const { t } = i18n.global
    return {
      model,
      t,
    }
  },
})
</script>
