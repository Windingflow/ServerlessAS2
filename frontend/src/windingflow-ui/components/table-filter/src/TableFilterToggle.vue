<template>
  <div class="table-filter-toggle">
    <el-popover :visible="visible" placement="bottom-end" :width="'auto'" popper-class="table-filter-popper">
      <template #reference>
        <el-button type="primary" link @click.stop="visible = !visible">
          <svg v-if="!visible" stroke="currentColor" fill="currentColor" stroke-width="0" viewBox="0 0 512 512" height="21" width="21" xmlns="http://www.w3.org/2000/svg">
            <path fill="none" stroke-miterlimit="10" stroke-width="32" d="M448 256c0-106-86-192-192-192S64 150 64 256s86 192 192 192 192-86 192-192z"></path>
            <path fill="none" stroke-linecap="round" stroke-linejoin="round" stroke-width="32" d="M144 208h224m-192 64h160m-112 64h64"></path>
          </svg>
          <svg v-else stroke="currentColor" fill="currentColor" stroke-width="0" viewBox="0 0 512 512" height="21" width="21" xmlns="http://www.w3.org/2000/svg">
            <path d="M256 48C141.31 48 48 141.31 48 256s93.31 208 208 208 208-93.31 208-208S370.69 48 256 48zm32 304h-64a16 16 0 010-32h64a16 16 0 010 32zm48-64H176a16 16 0 010-32h160a16 16 0 010 32zm32-64H144a16 16 0 010-32h224a16 16 0 010 32z"></path>
          </svg>
        </el-button>
      </template>
      <CurdForm v-model="formModel" :form-schema="props.formSchema" class="table-filter-toggle-form" inline @change="onChange"></CurdForm>
    </el-popover>
  </div>
</template>
<script lang="ts" setup>
import { PropType, ref, computed } from "vue"
import { Fields, FormSchema } from "windingflow-ui"
import { CurdForm } from "windingflow-ui"

const props = defineProps({
  formSchema: {
    type: Object as PropType<FormSchema>,
    default: () => ({}),
  },
  form: {
    type: Object as PropType<Fields>,
    default: () => ({}),
  },
})
const emits = defineEmits(["update:form", "change", "visibleChange"])
const formModel = computed({
  get() {
    return props.form
  },
  set(val) {
    emits("update:form", val)
  },
})
const visible = ref(false)
const onChange = () => {
  setTimeout(() => {
    emits("change", props.form)
  })
}

watch(
  () => visible.value,
  (val) => {
    emits("visibleChange", val)
  }
)
</script>
