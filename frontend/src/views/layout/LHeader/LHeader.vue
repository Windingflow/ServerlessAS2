<template>
  <el-header class="l-header">
    <div class="header-left">
      <div class="title">Serverless AS2</div>
      <LMenu mode="horizontal" />
    </div>
    <div class="header-right">
      <LHeaderRight />
    </div>
  </el-header>
</template>
<script lang="ts" setup>
import { Ref } from "vue"
import LMenu from "../LMenu/LMenu.vue"
import LHeaderRight from "../SLHeaderRight/LHeaderRight.vue"
import { AppRow } from "windingflow-ui/api/modules/apps/types"
import Api from "windingflow-ui/api"

const store = useStore()
const appList: Ref<AppRow[]> = ref([])
const loading = ref(false)
const appId = computed(() => store.state.user.appId)
const appName = computed(() => {
  return appList.value.find((item) => item.id === appId.value)?.name
})

const getAppList = async () => {
  // loading.value = true
  // appList.value = await (await Api.apps.list()).data
  // loading.value = false
}
getAppList()
const tohome = () => {
  if (import.meta.env.DEV) {
    location.href = "http://127.0.0.1:8010"
  } else {
    location.href = location.protocol + "//home" + location.origin.split("edigateway").pop()
  }
}

// const appId = computed()
</script>
<style lang="scss" scoped>
.el-header {
  --el-header-height: 50px;
  --header-bg: linear-gradient(to right, #1e293b, #1f2937, #111827);
  --header-text-color: rgba(156, 163, 175, 1);
  background: var(--header-bg);
  color: var(--header-text-color);
  display: flex;
  justify-content: space-between;
  align-items: center;
  .header-left {
    display: flex;
    align-items: center;
    flex: 1;
    .home {
      margin-right: 10px;
      font-size: 20px;
      color: #fff;
      cursor: pointer;
      i {
        font-size: 24px;
      }
    }
    .title {
      font-size: 20px;
      color: #fff;
      font-weight: 700;
      white-space: nowrap;
    }
  }
}
</style>
