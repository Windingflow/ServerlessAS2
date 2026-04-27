<template>
  <div class="s-menu">
    <el-menu :default-active="defaultActive" :router="true" v-bind="{ ...$attrs }">
      <template v-for="(item, i) in routes" :key="i">
        <LMenuItem :menu="item" />
      </template>
    </el-menu>
  </div>
</template>
<script lang="ts" setup>
import { computed } from "vue"
import { useRoute, useRouter, RouteRecordRaw } from "vue-router"
import LMenuItem from "./LMenuItem.vue"
const route = useRoute()
const router = useRouter()
const allroutes = router.getRoutes()
const rootRoute = allroutes.find((a) => a.path == "/" && a.children.length)
const getChildren = (childrens: Array<RouteRecordRaw>, parentPath: string) => {
  const result: Array<RouteRecordRaw> = []
  for (let i in childrens) {
    const child = childrens[i]
    let children: Array<RouteRecordRaw> = []
    if (child.children && child.children.length) {
      children = getChildren(child.children, child.path)
    }
    const { path, name, meta = {} } = child
    if (child.name) {
      const prefix = !/^\//.test(path) ? "/" : ""
      result.push({
        path: parentPath + prefix + path,
        name,
        children,
        meta,
      } as RouteRecordRaw)
    }
  }
  return result
}
const routes = getChildren(rootRoute?.children || [], "")
const defaultActive = computed(() => {
  let routeArray = route.path.split("/")
  if (routeArray.length > 3) {
    return "/" + routeArray[1] + "/" + routeArray[2]
  }
  return route.path
})
</script>
<style scoped lang="scss">
.s-menu {
  border: 0;
  flex: 1;
  width: 100%;
  min-width: 0px;
  margin-left: 20px;
  --el-menu-bg-color: transparent;
  --el-menu-border-color: transparent;
  --el-menu-hover-text-color: rgba(249, 250, 251, 1);
  --el-menu-hover-bg-color: transparent;
  --el-menu-active-color: rgba(249, 250, 251, 1);
  --el-menu-base-level-padding: 10px;

  --el-menu-text-color: var(--header-text-color);
  --el-menu-item-height: 32px;
  --menu-item-border-radius: 3px;
  --menu-margin: 8px;

  :deep(.el-menu--horizontal) {
    > .el-sub-menu .el-sub-menu__title:hover {
      background: none;
    }
    > .el-menu-item {
      border: none;
      &.is-active {
        border: 0;
      }
      a {
        text-decoration: none;
      }
    }
  }
}
</style>
