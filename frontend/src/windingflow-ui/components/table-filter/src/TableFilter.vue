<template>
  <div class="table-filter">
    <slot name="prefix"></slot>
    <CurdForm v-model="form" inline :form-schema="formSchema" @change="onChange">
      <template #searchInput>
        <div v-if="currentInput?.prop" class="search-box">
          <el-dropdown v-if="inputList.length > 1" @command="handleCommand">
            <span class="el-dropdown-link">
              <span>{{ currentInput.label }}</span
              ><el-icon class="el-icon--right"><arrow-down /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item v-for="(item, i) in inputList" :key="item.prop" :command="i">{{ item.label }}</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <input v-if="currentInput?.prop" v-model="form[currentInput.prop]" class="input" type="text" :placeholder="'Search ' + currentInput.label" v-bind="currentInput.props" @blur="onInputSearch" />
          <button class="btn-search" @click="onInputSearch">
            <el-icon><Search /></el-icon>
          </button>
          <button v-if="currentInput?.prop && form[currentInput.prop]" class="btn-close" @click="clearInput">
            <el-icon><Close /></el-icon>
          </button>
        </div>
      </template>
    </CurdForm>
    <TableFilterToggle v-if="inFormSchema.formItem.length" v-model:form="form" :form-schema="inFormSchema" @change="onChange" @visible-change="onVisibleChange" />
    <slot name="suffix"></slot>
  </div>
</template>
<script lang="ts">
import { defineComponent } from "vue"
export default defineComponent({
  name: "TableFilter",
})
</script>
<script lang="ts" setup>
import { Search, Close, ArrowDown } from "@element-plus/icons-vue"
import { PropType, ref, Ref, watch } from "vue"
import { FilterSchemaItem } from "./types"
import { CurdForm, Fields, FormSchema } from "windingflow-ui"
import TableFilterToggle from "./TableFilterToggle.vue"
import { ElDropdown, ElDropdownMenu, ElDropdownItem, ElBadge, ElIcon } from "element-plus"
const props = defineProps({
  filterSchema: {
    type: Array as PropType<FilterSchemaItem[]>,
    default: () => [],
  },
  listQuery: {
    type: Object as PropType<Fields>,
    default: () => ({}),
  },
})
const emits = defineEmits(["search", "visibleChange"])
const form: Ref<any> = ref(props.listQuery)
const formSchema = ref<FormSchema>({ formItem: [] })
const inFormSchema = ref({ formItem: [] })
const inputList = computed(() => props.filterSchema.filter((a) => a.type == "input"))
const currentInputIndex = ref(0)
const currentInput = computed(() => inputList.value[currentInputIndex.value])
const init = () => {
  formSchema.value.formItem = [{ prop: "searchInput", formItemProps: { style: { flex: 1 } }, sortIndex: 100 }, ...props.filterSchema.filter((a) => !a.in && typeof a.type != "undefined" && a.type != "input")].sort((a, b) => {
    return (b.sortIndex || 0) - (a.sortIndex || 0)
  })

  inFormSchema.value.formItem = props.filterSchema
    .filter((a) => a.in)
    .map((a) => {
      const { in: in1, ...args } = a // 此操作去掉in字段，仅仅是避免ts报错
      return args
    })
}
init()
watch(
  () => props.filterSchema,
  () => {
    init()
  }
)
const onChange = () => {
  setTimeout(() => {
    emits("search", form.value)
  })
}
const onInputSearch = () => {
  const txt = form.value[currentInput.value.prop] || ""
  const ps = currentInput.value?.props
  if (txt && ps?.min && ps?.min > txt.length) {
    return
  }
  onChange()
}
const clearInput = () => {
  if (currentInput.value?.prop) {
    form.value[currentInput.value.prop] = ""
    onChange()
  }
}
const onVisibleChange = (val: boolean) => {
  emits("visibleChange", val)
}
const handleCommand = (command: string) => {
  if (currentInput.value && form.value[currentInput.value.prop]) {
    form.value[currentInput.value.prop] = ""
  }
  currentInputIndex.value = command
}
const clearFields = () => {
  for (let i in form.value) {
    form.value[i] = ""
  }
}
defineExpose({ query: form, clearFields })
</script>
