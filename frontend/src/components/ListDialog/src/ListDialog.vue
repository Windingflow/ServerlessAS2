<template>
  <el-dialog v-model="state.visible" :title="title" width="900px" v-bind="$attrs" :before-close="onBeforeClose" :custom-class="fullHeight ? 'form-dialog-full-height' : ''">
    <div class="search-box">
      <input v-model="searchText" class="input" type="text" :placeholder="search.placeholder" />
      <div v-if="searchText" class="btn-close" @click="searchText = ''">
        <el-icon><Close /></el-icon>
      </div>
      <div class="btn">
        <el-icon><Search /></el-icon>
      </div>
    </div>
    <div class="header-box" v-html="props.header"></div>
    <div class="product-list">
      <div v-for="(item, i) in list" :key="i" class="item" @click="select(item)">
        <div class="name" v-html="item.label"></div>
        <div v-if="selectedList.some((a) => a.value == item.value)" class="check">
          <el-icon><Check /></el-icon>
        </div>
      </div>
      <div v-if="loading" class="empty">
        <el-icon class="is-loading"><Loading /></el-icon>
      </div>
      <div v-if="!loading && list.length <= 0" class="empty">{{ t("common.label.noData") }}</div>
    </div>
    <div v-if="props.multi" class="footer">
      <div class="select-info">{{ selectedList.length }} {{ t("common.label.selected") }}</div>
      <div class="controls">
        <el-button type="primary" link :disabled="selectedList.length <= 0 || state.confirmLoading" :loading="state.confirmLoading" @click="complete">{{ t("common.opt.complete") }}</el-button>
      </div>
    </div>
  </el-dialog>
</template>

<script lang="ts" setup>
import { Check, Loading, Search, Close } from "@element-plus/icons-vue"
import { reactive, ref, PropType, Ref } from "vue"
import { ElDialog, ElButton, ElIcon } from "element-plus"
import { ListItem } from "./types"
import i18n from "@/locales"

const props = defineProps({
  title: {
    type: String,
    default: "",
  },
  multi: {
    type: Boolean,
    default: false,
  },
  remove: {
    // 移除模态框
    type: Function as PropType<() => void>,
    default: null,
  },
  fetchData: {
    type: Function as PropType<() => ListItem[]>,
    default: null,
  },
  fullHeight: {
    type: Boolean,
    default: false,
  },
  handleClose: {
    // 点击取消或关闭弹窗
    type: Function,
    default: null,
  },
  handleOk: {
    // 点击确定
    type: Function,
    default: null,
  },
  confirmBtnText: {
    type: String,
    default: "",
  },
  search: {
    type: Object,
    default: () => ({}),
  },
  header: {
    type: String,
    default: "",
  },
  // 已选中的值，此处作为两个作用，1默认勾选这些已选中的，2complete时将这些值一起返回
  selectedIds: {
    type: Array as PropType<string[]>,
    default: () => [],
  },
})
const { t } = i18n.global
const state = reactive({
  visible: true,
  confirmLoading: false,
})
const searchText = ref("")
const complete = async () => {
  let pass = undefined
  if (props.handleOk) {
    state.confirmLoading = true
    pass = await (props.handleOk && props.handleOk(selectedList.value)).finally(() => (state.confirmLoading = false))
  }
  if (typeof pass == "undefined" || pass) {
    state.visible = false
    onCancel()
  }
}
const onCancel = () => {
  state.visible = false
  setTimeout(() => {
    props.remove && props.remove()
  }, 500)
}
const onBeforeClose = () => {
  state.visible = false
  setTimeout(() => {
    props.handleClose && props.handleClose()
    props.remove && props.remove()
  }, 500)
}

const originList: Ref<ListItem[]> = ref([])
const list: Ref<ListItem[]> = ref([])
const selectedList: Ref<ListItem[]> = ref([])

watch(
  () => searchText.value,
  (val) => {
    selectedList.value = []
    list.value = originList.value.filter((a) => a.label.includes(val))
  }
)
const select = (row: ListItem) => {
  if (state.confirmLoading) return
  const index = selectedList.value.indexOf(row)
  if (index > -1) {
    selectedList.value.splice(index, 1)
  } else {
    selectedList.value.push(row)
  }
  if (!props.multi) {
    complete()
  }
}

const loading = ref(false)
const init = async () => {
  if (props.fetchData) {
    loading.value = true
    list.value = originList.value = []
    list.value = originList.value = await props.fetchData()
    loading.value = false
  }
  if (props.selectedIds) {
    selectedList.value = list.value.filter((a) => props.selectedIds.includes(a.value))
  }
}
init()
</script>
<style lang="scss" scoped>
.product-list {
  height: 380px;
  overflow: auto;
  margin-top: 16px;
  .item {
    padding: 8px;
    line-height: 20px;
    border-bottom: 1px solid var(--el-border-color-light);
    display: flex;
    align-items: center;
    justify-content: space-between;
    position: relative;
    cursor: pointer;
    &:hover {
      background-color: rgb(243, 244, 246);
    }
    .name {
      flex: 1;
    }
    .check {
      position: absolute;
      font-size: 20px;
      color: var(--el-color-success);
      right: 8px;
      top: 50%;
      transform: translateY(-50%);
    }
  }
}
.empty {
  text-align: center;
  color: #999;
}
.search-box {
  position: relative;
  .input {
    width: 100%;
    padding: 4px 16px;
    border-radius: 12px;
    background-color: #fff;
    outline: none;
    border: none;
    line-height: 20px;
    vertical-align: top;
    &::-webkit-input-placeholder {
      color: #ccc;
      font-weight: normal;
    }
  }
  .btn-close {
    position: absolute;
    top: 50%;
    transform: translateY(-50%);
    line-height: 1;
    cursor: pointer;
    opacity: 0.5;
    right: 50px;
    &:hover {
      opacity: 0.8;
    }
  }
  .btn {
    position: absolute;
    top: 50%;
    transform: translateY(-50%);
    right: 0;
    padding: 0 20px;
    opacity: 0.7;
    line-height: 1;
    cursor: pointer;
  }
}
.footer {
  display: flex;
  justify-content: space-between;
  margin-top: 24px;
  padding-bottom: 24px;
  .select-info {
    font-size: 12px;
    opacity: 0.7;
  }
}
</style>
