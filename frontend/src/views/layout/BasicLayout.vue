<template>
  <el-container class="page-container" direction="vertical">
    <LHeader />
    <el-container class="right-container" direction="vertical">
      <router-view v-slot="{ Component }">
        <keep-alive :include="aliveIncludes">
          <component :is="Component" />
        </keep-alive>
      </router-view>
    </el-container>
    <LFooter />
  </el-container>
</template>
<script setup lang="ts">
import LHeader from "./LHeader/LHeader.vue"
import LFooter from "./LFooter/LFooter.vue"

const store = useStore()
const aliveIncludes = computed(() => store.state.app.aliveIncludes)
</script>
<style scoped lang="scss">
.page-container {
  background: var(--el-bg-color-page);
  height: 100vh;
}

.right-container {
  flex: 1;
  position: relative;
}
</style>
