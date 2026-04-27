<template>
  <div class="constant-status-step">
    <template v-for="(item, i) in stepOptions" :key="i">
      <div class="item" :class="{ active: activeIndex >= i }"><ConstantStatus :value="item.value" :options="props.options" /></div>
      <div v-if="i < stepOptions.length - 1" class="item item-arrow" :class="{ active: activeIndex > i }">
        <el-icon><Right /></el-icon>
      </div>
    </template>
  </div>
</template>
<script lang="ts">
import { defineComponent } from "vue"
export default defineComponent({
  name: "ConstantStatusStep",
})
</script>
<script lang="ts" setup>
import { computed, PropType } from "vue"
import { OptionItem } from "./types"
import { Right } from "@element-plus/icons-vue"
const props = defineProps({
  value: {
    type: [String, Number, Boolean],
    default: "",
  },
  options: {
    type: Array as PropType<Array<OptionItem>>,
    default: () => [],
  },
})

const activeIndex = computed(() => props.options.findIndex((a) => a.value == props.value))
const stepOptions = computed(() => {
  const current = props.options.find((a) => a.value == props.value)
  return props.options.filter((item) => (current?.single ? item.single : !item.single))
})
</script>
