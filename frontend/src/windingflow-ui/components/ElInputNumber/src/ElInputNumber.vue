<template>
  <div class="input-number" v-bind="$attrs">
    <span v-if="$attrs.prefix || $slots.prefix" class="input-number--prefix">{{ $attrs.prefix }}<slot name="prefix"></slot></span>
    <input-number v-model="model" class="input-number-input" @input="inputChange" v-bind="$attrs" />
  </div>
</template>
<script lang="ts">
import { ElInputNumber as InputNumber } from "element-plus"
import { defineComponent } from "vue"
export default defineComponent({
  name: "ElInputNumber",
})
</script>
<script lang="ts" setup>
// 1.解决输入非法数字，例如 1+2.3,目前输入1+2.3后，会自动处理为12.3
const props = defineProps({
  modelValue: {
    type: Number,
    default: 0,
  },
})

const emit = defineEmits(["update:modelValue"])

const model = computed({
  get: () => props.modelValue,
  set: (val) => emit("update:modelValue", val),
})

const inputChange = (val: number) => {
  const initVal = model.value
  const regex = /^[-+]?[0-9]*\.?[0-9]+$/
  if (!regex.test("" + val)) {
    nextTick(() => {
      model.value = initVal
    })
  }
}
</script>
<style lang="scss" scoped>
.input-number {
  position: relative;
  display: inline-flex;
  width: 100%;
  .input-number-input {
    width: 100%;
  }
  .input-number--prefix {
    position: absolute;
    left: 5px;
    top: 50%;
    transform: translateY(-50%);
    z-index: 1;
    color: var(--el-text-color-placeholder);
    display: flex;
    align-items: center;
    justify-content: center;
    + :deep(.el-input-number) {
      &.is-without-controls .el-input__wrapper {
        padding-left: 30px;
      }
      .el-input__inner {
        text-align: right;
      }
    }
  }
}
</style>
