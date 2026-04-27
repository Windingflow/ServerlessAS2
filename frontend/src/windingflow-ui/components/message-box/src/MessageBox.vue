<template>
  <transition name="fade">
    <div v-if="visible" class="message-box" :style="{ 'z-index': zIndex }">
      <div class="wrapper">
        <div v-if="!hideClose" class="btn-close" @click="close">
          <el-icon><Close /></el-icon>
        </div>
        <div class="header" :class="[props.type]">
          <el-icon v-if="props.type == 'warning'"><WarningFilled /></el-icon>
          <el-icon v-if="props.type == 'error'"><CircleCloseFilled /></el-icon>
          <el-icon v-if="props.type == 'success'"><SuccessFilled /></el-icon>
          <span>{{ props.title || props.type.replace(/^[a-z]/, (R1) => R1.toLocaleUpperCase()) }}</span>
        </div>
        <div class="body" v-html="props.message"></div>
        <div v-if="!hiddenFooter" class="footer">
          <el-button type="primary" v-bind="props.confirmBtnProps" round :disabled="loading" :loading="loading" @click="confirm">{{ props.confirmBtnText || t("common.opt.ok") }}</el-button>
          <el-button v-if="!hiddenCancel" type="primary" link round :disabled="loading" v-bind="cancelBtnProps" @click="cancel">{{ props.cancelBtnText || t("common.opt.cancel") }}</el-button>
        </div>
      </div>
    </div>
  </transition>
</template>
<script lang="ts" setup>
import { onMounted, ref, PropType } from "vue"
import { WarningFilled, CircleCloseFilled, SuccessFilled, Close } from "@element-plus/icons-vue"
import { IType } from "./types"
import { useZIndex } from "element-plus"
import i18n from "windingflow-ui/utils/locales"
const { t } = i18n.global
const props = defineProps({
  type: {
    type: String as PropType<IType>,
    default: "",
  },
  title: {
    type: String,
    default: "",
  },
  message: {
    type: String,
    default: "",
  },
  confirmBtnText: {
    type: String,
    default: "",
  },
  confirmBtnProps: {
    type: Object as PropType<{ [key: string]: any }>,
    default: () => ({}),
  },
  cancelBtnText: {
    type: String,
    default: "",
  },
  cancelBtnProps: {
    type: Object as PropType<{ [key: string]: any }>,
    default: () => ({}),
  },
  remove: {
    type: Function as PropType<() => void>,
    default: null,
  },
  confirm: {
    type: Function as PropType<(() => Promise<boolean | void>) | (() => boolean | void)>,
    default: null,
  },
  onCancel: {
    type: Function,
    default: null,
  },
  onClose: {
    type: Function,
    default: null,
  },
  hideClose: {
    type: Boolean,
    default: false,
  },
  hiddenFooter: {
    type: Boolean,
    default: false,
  },
  hiddenCancel: {
    type: Boolean,
    default: false,
  },
})
const visible = ref(false)
const loading = ref(false)
const { nextZIndex } = useZIndex()
const zIndex = nextZIndex()
const close = () => {
  visible.value = false
  setTimeout(() => {
    props.onClose && props.onClose()
    props.remove && props.remove()
  }, 500)
}
const cancel = () => {
  if (props.onCancel) {
    props.onCancel()
  }
  close()
}
const confirm = async () => {
  if (props.confirm) {
    const result = props.confirm()
    if (Object.prototype.toString.call(result) == "[object Promise]") {
      loading.value = true
      result
        .then((res) => {
          if (typeof res == "undefined" || res) {
            close()
          }
        })
        .finally(() => {
          loading.value = false
        })
    } else if (typeof result == "undefined" || result) {
      close()
    }
  } else {
    close()
  }
}
onMounted(() => {
  visible.value = true
})
</script>
<style lang="scss" scoped>
.fade-enter-active {
  animation: fadeIn 0.5s;
  .wrapper {
    animation: dialog-fade-in 0.5s;
  }
}

.fade-leave-active {
  animation: fadeOut 0.5s;
  .wrapper {
    animation: dialog-fade-out 0.5s;
  }
}
.message-box {
  position: fixed;
  width: 100%;
  height: 100%;
  top: 0;
  left: 0;
  backdrop-filter: blur(8px);
  background-color: rgba(229, 231, 235, 0.9);
  z-index: 1000;
  display: flex;
  justify-content: center;
  flex-direction: column;
  align-items: center;
  transition: all 0.5s;
  &.open {
    animation: fadeIn 0.5s;
    .wrapper {
      animation: dialog-fade-in 0.5s;
    }
  }
  .wrapper {
    background-color: #fff;
    border-radius: 12px;
    padding: 40px;
    max-width: 900px;
    margin: -2.5em 32px 0;
    position: relative;
    width: 80%;
    .header {
      font-size: 30px;
      font-weight: 600;
      display: flex;
      align-items: center;
      .el-icon {
        margin-right: 15px;
        font-size: 40px;
      }
      &.warning {
        color: rgb(249, 115, 22);
      }
      &.error {
        color: rgb(220, 38, 38);
      }
      &.success {
        color: rgb(38, 220, 128);
      }
    }
    .btn-close {
      position: absolute;
      top: 0;
      right: 0;
      padding: 20px;
      z-index: 20;
      font-size: 30px;
      opacity: 0.5;
      cursor: pointer;
      &:hover {
        opacity: 0.9;
      }
    }
    .body {
      line-height: 26px;
      margin-top: 32px;
      font-size: 16px;
      max-height: calc(100vh - 300px);
      overflow: auto;
    }
    .footer {
      margin-top: 32px;
      padding-top: 32px;
      border-top: 1px solid var(--el-border-color-light);
      .el-button {
        &.el-button--primary {
          padding: 8px 24px;
          font-weight: 600;
          height: 36px;
          line-height: 20px;
        }
      }
    }
  }
}
@keyframes fadeIn {
  0% {
    opacity: 0;
  }
  100% {
    opacity: 1;
  }
}
@keyframes fadeOut {
  0% {
    opacity: 1;
  }
  100% {
    opacity: 0;
  }
}
</style>
