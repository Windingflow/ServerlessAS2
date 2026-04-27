<template>
  <el-table-column v-if="!props.schema.hidden" :fixed="props.schema.fixed" v-bind="getColumnAttrs">
    <template #header>
      <div class="header-td" :class="[props.schema.align]">
        <slot name="header"></slot>
        <span v-if="!props.isSlotHeader" class="tit">{{ props.schema.header ? props.schema.header : props.schema.label }}</span>
      </div>
    </template>
    <template #default="scope">
      <slot v-bind="scope"></slot>
      <template v-if="!props.isSlot">
        <ConstantStatus v-if="props.schema.options" :value="scope.row[props.schema.prop]" :options="props.schema.options" />
        <template v-else-if="props.schema.form && props.schema.form.component == 'file'">
          <el-image :src="scope.row[props.schema.prop]" :preview-src-list="[scope.row[props.schema.prop]]" style="width: 40px; height: 40px; vertical-align: top" fit="cover" @click.stop></el-image>
        </template>
        <span v-else-if="props.schema.html" v-html="getValue(scope)"></span>
        <span v-else>{{ getValue(scope) }}</span>
      </template>
    </template>
  </el-table-column>
</template>
<script lang="ts" setup>
import { computed } from "vue"
import { ConstantStatus } from "windingflow-ui"
import { ElTableColumn, ElImage } from "element-plus"
const props = defineProps({
  schema: {
    type: Object,
    default() {
      return {}
    },
  },
  isSlot: {
    type: Boolean,
    default: false,
  },
  isSlotHeader: {
    type: Boolean,
    default: false,
  },
  option: {
    type: Object,
    default: () => ({}),
  },
})
const getColumnAttrs = computed(() => {
  const { children, ...args } = props.schema
  return args || children
})
const getValue = (scope: any) => {
  let val = scope.row[props.schema.prop]
  if (props.schema.formatter) {
    val = props.schema.formatter(scope.row, scope.column, val, scope.index)
    return val
  }
  return typeof val == "undefined" ? "--" : val
}
</script>
