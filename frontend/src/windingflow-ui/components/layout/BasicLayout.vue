<template>
  <el-container class="page-container" direction="vertical">
    <LHeader>
      <template #logoRight><slot name="logoRight"></slot></template>
      <template #right><slot name="headerRight"></slot></template>
      <template #user><slot name="userInner"></slot></template>
    </LHeader>
    <el-container class="right-container" direction="vertical">
      <router-view />
    </el-container>
    <slot name="footer"></slot>
  </el-container>
</template>
<script setup lang="ts">
import LHeader from "./components/LHeader/LHeader.vue"
import { provideSetting } from "./hooks/useSetting"
const props = defineProps({
  setting: {
    type: Object,
    default: null,
  },
})
if (props.setting) {
  provideSetting(props.setting)
}
watch(
  () => props.setting,
  (val) => {
    const a = JSON.parse(JSON.stringify(val))
    provideSetting(a)
  }
)
</script>
<style scoped lang="scss">
.page-container {
  background: var(--el-bg-color-page);
  // height: 100vh;
  min-height: 100vh;
}

.right-container {
  flex: 1;
  position: relative;
}
</style>
