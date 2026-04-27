<template>
  <el-header class="l-header">
    <div class="header-left">
      <div v-if="!setting.hideHome" class="home" @click="tohome">
        <el-icon><IconHome /></el-icon>
      </div>
      <div class="title">{{ setting.title }}</div>
      <slot name="logoRight"></slot>
      <LMenu mode="horizontal" />
    </div>
    <div class="header-right">
      <slot name="right"></slot>
      <slot name="user"></slot>
      <LHeaderRight v-if="!$slots.user" />
    </div>
  </el-header>
</template>
<script lang="ts" setup>
import LMenu from "../LMenu/LMenu.vue"
import LHeaderRight from "./LHeaderRight.vue"
import { IconHome } from "windingflow-ui/components/icons-vue"
import { useSetting } from "../../hooks/useSetting"
const setting = useSetting()

const tohome = () => {
  if (import.meta.env.DEV) {
    location.href = "http://127.0.0.1:8010"
  } else {
    const rs = location.host.split(".").slice(2)
    location.href = location.protocol + "//" + ["home", ...rs].join(".")
  }
}
</script>
<style lang="scss" scoped>
.el-header {
  --el-header-height: 50px;
  --el-menu-horizontal-height: 50px;
  --header-bg: ;
  --header-text-color: rgba(156, 163, 175, 1);
  background: var(--layout-header-bg, linear-gradient(to right, #1e293b, #1f2937, #111827));
  color: var(--header-text-color);
  display: flex;
  justify-content: space-between;
  align-items: center;
  .header-left {
    display: flex;
    align-items: center;
    flex: 1;
    min-width: 0px;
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
  .header-right {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }
}
</style>
