<template>
  <el-config-provider :locale="locale">
    <router-view v-slot="{ Component }">
      <keep-alive :include="aliveIncludes">
        <component :is="Component" />
      </keep-alive>
    </router-view>
  </el-config-provider>
</template>
<script setup lang="ts">
import { Storage } from "windingflow-ui/utils/Storage"
import zhCn from "element-plus/dist/locale/zh-cn"
import { initMessage } from "windingflow-ui/utils/common/message"

const locale = ref(Storage.get("lang") == "zh" ? zhCn : null)
const store = useStore()
const aliveIncludes = computed(() => store.state.app.aliveIncludes)
initMessage()
</script>

<style></style>
