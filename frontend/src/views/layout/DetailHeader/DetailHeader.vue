<template>
  <div ref="detailHeaderRef" class="detail-header">
    <div class="header-left">
      <el-button class="btn-back" type="primary" link :icon="ArrowLeftBold" @click="goBack"></el-button>
      <div class="title">{{ props.title }}<slot name="title"></slot></div>
    </div>
    <div class="header-right"><slot name="right"></slot></div>
  </div>
</template>
<script lang="ts" setup>
import { ArrowLeftBold } from "@element-plus/icons-vue"

const router = useRouter()
const props = defineProps({
  title: {
    type: String,
    default: "",
  },
})

const goBack = () => {
  router.back()
}
</script>
<style lang="scss" scoped>
.detail-header {
  position: sticky;
  top: 0;
  padding: 15px 20px;
  border-bottom: 1px solid var(--el-border-color);
  background: var(--el-bg-color-page);
  z-index: 100;
  display: flex;
  justify-content: space-between;
  .header-left {
    display: flex;
    font-weight: 700;
    font-size: 20px;
    align-items: center;
    .btn-back {
      font-size: 24px;
      font-weight: 700;
    }
  }
}
</style>
