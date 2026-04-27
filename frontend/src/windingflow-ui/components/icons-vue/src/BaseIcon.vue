<template>
  <i class="iconfont" :class="[props.name]"></i>
</template>
<script setup lang="ts">
const props = defineProps({
  name: {
    type: String,
    default: "",
  },
})
</script>
