<template>
  <div ref="detailHeaderRef" class="detail-header">
    <div class="header-left">
      <el-button v-if="hasBack" class="btn-back" type="primary" link :icon="ArrowLeftBold" @click="goBack"></el-button>
      <div class="title">{{ props.title }}<slot name="title"></slot></div>
    </div>
    <div class="header-right"><slot name="right"></slot></div>
  </div>
</template>
<script lang="ts" setup>
import { ArrowLeftBold } from "@element-plus/icons-vue"
import { PropType, computed } from "vue"

const router = useRouter()
const route = useRoute()
const props = defineProps({
  title: {
    type: String,
    default: "",
  },
  back: {
    type: Function as PropType<() => void>,
    default: null,
  },
})
const hasBack = computed(() => {
  return typeof props.back == "undefined" || props.back === null || !!props.back
})
const goBack = () => {
  if (props.back && props.back instanceof Function) {
    props.back()
  } else {
    if (router.options.history.state.back) {
      router.back()
    } else {
      router.replace(route.meta?.parent || "/")
    }
  }
}
</script>
<style lang="scss" scoped>
.detail-header {
  position: sticky;
  top: 0;
  padding: 5px 20px;
  border-bottom: 1px solid var(--el-border-color-light);
  background: rgba(243, 244, 246, 0.9);
  backdrop-filter: blur(8px);
  z-index: 100;
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 60px;
  .header-left {
    display: flex;
    font-weight: 700;
    font-size: 20px;
    align-items: center;
    .btn-back {
      font-size: 24px;
      font-weight: 700;
      margin-right: 10px;
    }
  }
  .header-right {
    display: flex;
    align-items: center;
  }
  :deep(.el-button) {
    + .el-button {
      margin-left: 32px;
    }
  }
  :deep(.el-button--primary:not(.is-link)) {
    height: 32px;
    line-height: 32px;
    padding-left: 24px;
    padding-right: 24px;
  }
}
</style>
