<template>
  <el-tag v-if="current" class="constant-status" v-bind="currentProps">
    <el-icon v-if="current.icon" :class="current.iconClass" style="margin-right: 5px">
      <component :is="current.icon" class="icon" :size="14" style="width: 12px; height: 12px" />
    </el-icon>
    <span class="name">{{ current.label }}</span>
  </el-tag>
  <span v-else>{{ value }}</span>
</template>
<script lang="ts">
import { defineComponent } from "vue"
export default defineComponent({
  name: "ConstantStatus",
})
</script>
<script lang="ts" setup>
import { computed, PropType } from "vue"
import { OptionItem } from "./types"
const props = defineProps({
  value: {
    type: [String, Number, Boolean],
    default: "",
  },
  options: {
    type: Array as PropType<Array<EnumsItem>>,
    default: () => [],
  },
})
const current = computed(() => {
  const result = props.options || []
  const value = props.value
  if (typeof value == "string" && value.indexOf(",") > -1) {
    var curs = result.filter((a) => value.indexOf(a.value + "") > -1)
    return {
      ...curs[0],
      label: curs.map((a) => a.label).join(","),
    }
  }
  return result && result.find((a) => a.value == props.value)
})
const currentProps = computed(() => {
  const defaults = { type: "default", class: [""], style: {} }
  const result = props.options || []
  const cur = result.find((a) => a.value == props.value)
  if (!cur) return {}
  const { label, value, border, type, ...args } = cur
  if (typeof border !== "undefined") {
    defaults.class = ["no-border"]
    defaults.style = args.color ? { color: args.color, backgroundColor: "transparent" } : {}
  }
  if (args.color && cur.effect == "dark") {
    defaults.style["--el-tag-bg-color"] = args.color
    defaults.style["--el-tag-border-color"] = args.color
  }
  // 判断type在不在里面
  if (!type) {
    defaults.type = "text"
  } else if (type && ["success", "info", "warning", "danger"].includes(type)) {
    defaults.type = type
  } else {
    defaults.class.push("el-tag--" + (type || "default"))
  }
  return { ...defaults, ...args }
})
</script>
<style lang="scss" scoped>
.name {
  line-height: 24px;
  display: inline-block;
}
</style>
