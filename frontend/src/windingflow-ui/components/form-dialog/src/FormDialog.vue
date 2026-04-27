<template>
  <el-dialog v-model="visible" :title="title" width="900px" v-bind="$attrs" :before-close="onBeforeClose" :close-on-click-modal="false" :class="fullHeight ? 'form-dialog-full-height' : ''">
    <curd-form ref="dynamicForm" v-model="form" :fields="fields" :form-schema="dFormSchema" />
    <template #footer>
      <span class="dialog-footer">
        <!-- <el-button :disabled="confirmLoading" round @click="onCancel()">Cancel</el-button> -->
        <el-button v-if="!!handleOk" :disabled="confirmLoading" type="primary" round @click="onOk"
          ><template v-if="!confirmLoading">{{ confirmBtnText || t("common.opt.ok") }}</template
          ><template v-else
            ><el-icon class="is-loading"><Loading /></el-icon><span style="margin-left: 5px">{{ t("common.loading") }}</span></template
          ></el-button
        >
        <el-button v-for="(item, i) in btns" :key="i" v-bind="item.props" @click="handleBtnClick(item)">{{ item.text }}</el-button>
      </span>
      <!-- 这里是bottom区域的显示，后期需要扩展成为支持传一个组件进来 -->
      <div v-if="bottom" v-html="bottom"></div>
    </template>
  </el-dialog>
</template>

<script lang="ts">
import { Loading } from "@element-plus/icons-vue"
import { defineComponent, reactive, shallowRef, toRefs, ref, PropType } from "vue"
import { ElDialog, ElButton } from "element-plus"
import { FormSchema, Fields } from "windingflow-ui"
import { BtnItem } from "./types"
import i18n from "windingflow-ui/utils/locales"
export default defineComponent({
  name: "FormDialog",
  components: { ElDialog, ElButton, Loading },
  props: {
    title: {
      type: String,
      default: "",
    },
    remove: {
      // 移除模态框
      type: Function as PropType<() => void>,
      default: null,
    },
    formSchema: {
      // 表单项
      type: Object as PropType<FormSchema>,
      default: () => ({}),
    },
    fields: {
      // 默认值，一般编辑时传入
      type: Object as PropType<Fields>,
      default: () => ({}),
    },
    btns: {
      type: Array as PropType<BtnItem[]>,
      default: () => [],
    },
    fullHeight: {
      type: Boolean,
      default: true,
    },
    setForm: {
      type: Function as PropType<(form: Fields) => void>,
      default: null,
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
    hiddenOnOk: {
      type: Boolean,
      default: false,
    },
    // 用于显示在ok按钮底部的提示信息，后期需要扩展成为支持传组件进来
    bottom: {
      type: String,
      default: "",
    },
  },
  setup(props) {
    const { t } = i18n.global
    const dynamicForm = ref()
    const form = ref<Fields>({})
    const state = reactive({
      visible: true,
      confirmLoading: false,
    })
    const dFormSchema = shallowRef(props.formSchema)
    const onOk = () => {
      dynamicForm.value
        ?.validate()
        .then(async () => {
          state.confirmLoading = true
          let pass = undefined
          if (props.handleOk) {
            pass = await (props.handleOk && props.handleOk(dynamicForm.value?.getForm(), form))
          }
          setTimeout(() => {
            state.confirmLoading = false
          }, 300)
          if (typeof pass == "undefined" || pass) {
            state.visible = false
            onCancel()
          }
        })
        .catch((e: Error) => {
          console.log(e)
          state.confirmLoading = false
        })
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
    if (props.setForm) {
      props.setForm(form)
    }
    const instance = getCurrentInstance()
    const handleBtnClick = (item: any) => {
      item.click && item.click(item, form.value, instance?.proxy)
    }

    return {
      ...toRefs(state),
      onOk,
      onCancel,
      onBeforeClose,
      handleBtnClick,
      dynamicForm,
      dFormSchema,
      form,
      t,
    }
  },
})
</script>
