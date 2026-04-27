<template>
  <router-view v-slot="{ Component }">
    <keep-alive :include="aliveIncludes">
      <component :is="Component" />
    </keep-alive>
  </router-view>
</template>
<script setup lang="ts">
const store = useStore()
const aliveIncludes = computed(() => store.state.app.aliveIncludes)
</script>
