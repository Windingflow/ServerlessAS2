<template>
  <el-sub-menu v-if="props.menu.children && props.menu.children.length" :index="props.menu.path">
    <template #title>
      <el-icon v-if="props.menu.meta && props.menu.meta.icon"><component :is="props.menu.meta.icon" /></el-icon>
      <i :class="props.menu.icon" class="icon"></i>
      <span class="name" :data-icon="props.menu.icon">{{ (props.menu.meta && props.menu.meta.title) || props.menu.name }}</span>
    </template>
    <template v-for="(sub, i) in props.menu.children" :key="i">
      <!-- <SMenuItem :menu="sub" /> -->
      <el-menu-item :index="sub.path">
        <el-icon v-if="sub.meta && sub.meta.icon"><component :is="sub.meta.icon" /></el-icon>
        <i v-if="sub.icon" :class="sub.icon" class="icon"></i>
        <span class="name">{{ (sub.meta && sub.meta.title) || sub.name }}</span>
      </el-menu-item>
    </template>
  </el-sub-menu>
  <el-menu-item v-else :index="props.menu.path">
    <router-link class="menu-link" :to="{ path: props.menu.path, query: { appId: $route.query.appId } }">
      <el-icon v-if="props.menu.meta && props.menu.meta.icon"><component :is="props.menu.meta.icon" /></el-icon>
      <i :class="props.menu.icon" class="icon"></i>
      <span class="name">{{ (props.menu.meta && props.menu.meta.title) || props.menu.name }}</span>
    </router-link>
  </el-menu-item>
</template>
<script lang="ts" setup>
interface Props {
  menu: any
}
const props = withDefaults(defineProps<Props>(), {
  menu: {},
})
</script>
<style lang="scss" scoped>
.menu-link {
  text-decoration: none;
  color: inherit;
  font-weight: normal;
}
</style>
