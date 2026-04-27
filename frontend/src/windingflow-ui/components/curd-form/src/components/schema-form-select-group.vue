<template>
  <el-select v-model="model" style="width: 100%" :loading="formItem.loading" :disabled="formItem.loading" v-bind="props" v-on="eventObject">
    <el-option-group v-for="group in formItem.options" :key="group.label" :label="group.label">
      <el-option v-for="item in group.options" :key="item.value" :label="item.label" :value="item.value" :disabled="item.disabled" />
    </el-option-group>
    <!-- <el-option v-if="props.all" value="" :label="t('common.label.all')"></el-option>
    <template v-for="option in formItem.options" :key="option.value">
      <el-option :value="option.value" :label="option.label" :disabled="option.disabled"></el-option>
    </template> -->
  </el-select>
</template>
<script lang="ts">
import { defineComponent, computed, PropType } from "vue"
import { FormItem, Fields } from "../types"
import i18n from "windingflow-ui/utils/locales"

export default defineComponent({
  name: "SchemaFormSelect",
  components: {},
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
