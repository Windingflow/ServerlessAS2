<template>
  <div class="pagination-footer">
    <el-button class="prev-btn" link type="primary" :disabled="listQuery.page === 1" @click="prev"
      ><el-icon><ArrowLeft /></el-icon
    ></el-button>
    <span class="page-text">{{ listQuery.page }}</span>
    <el-button class="next-btn" link type="primary" :disabled="(!paramsMap[listQuery.page + 1]?.exclusiveStartKey || JSON.stringify(paramsMap[listQuery.page + 1]?.exclusiveStartKey) === '{}') && !paramsMap[listQuery.page + 1]?.nextToken" @click="next"
      ><el-icon><ArrowRight /></el-icon
    ></el-button>
  </div>
</template>
<script lang="ts" setup>
import { ArrowLeft, ArrowRight } from "@element-plus/icons-vue"
const props = defineProps({
  listQuery: {
    type: Object,
    default() {
      return {
        page: 1,
      }
    },
  },
  paramsMap: {
    type: Object,
    default: null,
  },
})

const listQuery = computed({
  get: () => props.listQuery,
  set: (val) => emits("update:listQuery", val),
})
const emits = defineEmits(["update:listQuery", "on-change"])

const next = () => {
  listQuery.value.page++
  emits("update:listQuery", {
    page: listQuery.value.page,
    limit: listQuery.value.limit,
  })
  emits("on-change", listQuery.value.page)
}

const prev = () => {
  listQuery.value.page--
  emits("update:listQuery", {
    page: listQuery.value.page,
    limit: listQuery.value.limit,
  })
  emits("on-change", listQuery.value.page)
}
</script>
<style lang="scss" scoped>
.pagination-footer {
  margin: 15px 0;
  .prev-btn {
    margin-right: 12px;
  }
  .next-btn {
    margin-left: 12px;
  }
  .page-text {
    color: var(--el-text-color-secondary);
  }
}
</style>
