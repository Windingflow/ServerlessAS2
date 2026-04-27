<template>
  <el-tooltip :content="getTooltipContent()" v-bind="props.tooltip || {}">
    <el-button class="tooltip" type="primary" link>
      <el-icon><svg viewBox="0 0 1024 1024" xmlns="http://www.w3.org/2000/svg" data-v-78e17ca8=""><path fill="currentColor" d="M512 64a448 448 0 1 1 0 896 448 448 0 0 1 0-896zm0 832a384 384 0 0 0 0-768 384 384 0 0 0 0 768zm48-176a48 48 0 1 1-96 0 48 48 0 0 1 96 0zm-48-464a32 32 0 0 1 32 32v288a32 32 0 0 1-64 0V288a32 32 0 0 1 32-32z"></path></svg></el-icon>
    </el-button>
    <template #content>
      <div v-html="getTooltipContent()"></div>
    </template>
  </el-tooltip>
</template>
<script lang="ts" setup>
import { PropType } from "vue"
import { FormItem, Fields } from "./types"
const props = defineProps({
  tooltip: {
    type: [String, Function],
    default: null,
  },
  formItem: {
    required: true,
    type: Object as PropType<FormItem>,
  },
  formModel: {
    type: Object as PropType<Fields>,
    default: () => ({}),
  },
})

const is = (val: any, type: string) => {
  return Object.prototype.toString.call(val) === `[object ${type}]`
}
// 获取组件tooltip内容
const getTooltipContent = () => {
  const tooltip: any = props.tooltip
  if (!tooltip) {
    return ""
  }
  if (is(tooltip, "Function")) {
    return tooltip(props.formModel, props.formItem)
  }
  if (is(tooltip, "String")) {
    return tooltip
  }
  return ""
}
</script>