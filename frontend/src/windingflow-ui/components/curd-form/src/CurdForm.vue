<template>
  <el-form ref="schemaFormRef" :model="modelRef" :rules="rulesRef" label-position="left" v-bind="$attrs" class="curd-form" :label-width="sFormSchema.labelWidth" :style="getFormStyle" @submit.prevent>
    <template v-for="formItem in schemaItems" :key="formItem.prop">
      <el-form-item v-if="!$slots[formItem.prop + 'Item']" :label="formItem.label ? formItem.label + (!formItem.noColon ? ':' : '') : ''" :prop="formItem.prop" :label-width="formItem.labelWidth" :style="getFormItemStyle(formItem)" v-bind="getFormItemProps(formItem)">
        <slot :name="formItem.prop" :form-item="formItem" :form-model="modelRef"></slot>
        <FormItem v-if="!(formItem.prop && $slots[formItem.prop])" :form-item="formItem" :form-model="modelRef" @change="onChange">
          <template #prefix>
            <slot :name="formItem.prop + 'Prefix'" :form-item="formItem" :form-model="modelRef"></slot>
          </template>
          <template #suffix>
            <slot :name="formItem.prop + 'Suffix'" :form-item="formItem" :form-model="modelRef"></slot>
          </template>
        </FormItem>
        <slot :name="formItem.prop + 'Bottom'" :form-item="formItem" :form-model="modelRef"></slot>
      </el-form-item>
      <slot :name="formItem.prop + 'Item'" :form-item="formItem" :form-model="modelRef"></slot>
    </template>
    <template v-if="$slots['operate-button']">
      <el-form-item style="max-width: 100%">
        <slot name="operate-button"></slot>
      </el-form-item>
    </template>
  </el-form>
</template>

<script lang="ts">
import { defineComponent, reactive, ref, getCurrentInstance, computed, watch, PropType, nextTick } from "vue"
import { isFunction, isAsyncFunction, isObject } from "./utils/is"
import { deepClone } from "./utils/common"
import components from "./components"
import { FormSchema, Fields, FormItem as FormItemType } from "./types"
import FormItem from "./FormItem.vue"
export default defineComponent({
  name: "CurdForm",
  components: {
    ...components,
    FormItem,
  },
  props: {
    // 动态验证表单
    formSchema: {
      required: true,
      type: Object as PropType<FormSchema>,
    },
    // 预置字段默认值
    fields: {
      type: Object as PropType<Fields>,
      default: () => ({}),
    },
    modelValue: {
      type: Object as PropType<Fields>,
      default: undefined,
    },
  },
  emits: ["update:modelValue", "change"],
  setup(props, { emit, attrs }) {
    // a-form
    const schemaFormRef = ref()
    const sFormSchema = ref(props.formSchema)
    // 将外面传进来的form数据进行转化，如schema = {style: {color: '#fff' }} 转化为  form = {'style.color': '#fff'}
    const getForm = (obj: any, parentPrefix?: any) => {
      let result = {}
      for (let i in obj) {
        var formItem = obj[i]
        let child: any = {}
        const prefix = parentPrefix ? parentPrefix + "." + i : i
        const curShemaItem = sFormSchema.value.formItem.find((a) => a.prop == i)
        if (isObject(formItem) && !(curShemaItem && Object.keys(components).map((a) => a.replace("schema-", "").includes(curShemaItem.type)))) {
          child = getForm(formItem, prefix)
        } else {
          child[prefix] = formItem
        }

        result = { ...result, ...child }
      }
      return result
    }

    let isChangeIn = false
    let isChangeModel = false
    // 表单项
    const modelRef = reactive<Fields>({})

    watch(
      () => modelRef,
      (val) => {
        if (isChangeModel) return
        // console.log("curdform中modelRef的watch", JSON.stringify(val))
        // emit("update:modelValue", val)
        isChangeIn = true
        const model = deepClone(props.modelValue)
        // console.log(model, "model")
        for (let i in val) {
          if (i.indexOf(".") > -1) {
            const s = i.split(".")
            let index = 0
            let o = model
            while (o && index < s.length - 1) {
              if (!o[s[index]]) {
                o[s[index]] = {}
              }
              o = o[s[index]]
              index++
            }
            if (o) {
              o[s[s.length - 1]] = val[i]
            }
          } else {
            model && (model[i] = val[i])
          }
        }
        emit("update:modelValue", model)
        nextTick(() => {
          isChangeIn = false
        })
      },
      {
        deep: true,
      }
    )
    watch(
      () => props.modelValue,
      (val) => {
        if (isChangeIn) return
        // Object.assign(modelRef, val)
        // console.log("curdform中modelValue的watch", JSON.stringify(val), isChangeIn)

        // for (let i in modelRef) {
        //   delete modelRef[i]
        // }
        isChangeModel = true
        const value = getForm(val)
        Object.assign(modelRef, value)
        nextTick(() => {
          isChangeModel = false
        })
      },
      {
        deep: true,
      }
    )
    // 先从schema中读取默认值
    const schemaValues = sFormSchema.value.formItem.reduce<Fields>((previousValue, currentValue) => {
      currentValue.eventObject ??= {}
      typeof currentValue.value == "undefined" ? false : currentValue.prop && (previousValue[currentValue.prop] = currentValue.value)
      return previousValue
    }, {})
    Object.assign(modelRef, schemaValues)
    // 如果有默认值，则覆盖
    props.fields && Object.assign(modelRef, props.fields)
    props.modelValue && JSON.stringify(props.modelValue) !== "{}" && Object.assign(modelRef, getForm(props.modelValue))
    // props.modelValue && Object.assign(modelRef, props.modelValue)
    const instance = getCurrentInstance()
    // 异步设置默认数据
    sFormSchema.value.formItem.forEach(async (item) => {
      // 异步选项
      if (item.asyncOptions && (isFunction(item.asyncOptions) || isAsyncFunction(item.asyncOptions)) && (typeof item.auto == "undefined" || item.auto)) {
        item.loading = true
        item.options = await item.asyncOptions(modelRef, item).finally(() => (item.loading = false))
        item.eventObject?.optionLoaded && item.eventObject?.optionLoaded(modelRef, item, instance?.proxy)
      } else if (item.prop && item.asyncValue && (isFunction(item.asyncValue) || isAsyncFunction(item.asyncValue))) {
        // 异步默认值
        item.loading = true
        modelRef[item.prop] = await item.asyncValue(modelRef, item).finally(() => (item.loading = false))
      }
    })

    const schemaItems = computed(() => {
      return sFormSchema.value.formItem.filter((item) => {
        if (!item.hidden) {
          return true
        }
        if (item.hidden instanceof Function) {
          return !item.hidden(modelRef)
        }
        return !item.hidden
      })
    })
    // 生成表单验证规则
    const rulesRef = computed(() => {
      if (sFormSchema.value.rules instanceof Function) {
        return sFormSchema.value.rules(modelRef)
      }
      return sFormSchema.value.rules
    })

    // 供外部使用
    const validate = (callback: (valid: boolean) => void) => {
      return schemaFormRef.value.validate(callback)
    }
    // 调用某个表单项的异步数据接口
    const loadOptions = async (prop: string) => {
      const cur = sFormSchema.value.formItem.find((a) => a.prop == prop)
      if (cur && cur.asyncOptions) {
        cur.loading = true
        cur.options =
          (await cur
            .asyncOptions(modelRef, cur)
            .catch((err) => console.error("loadOptionError", err))
            .finally(() => (cur.loading = false))) || []
        cur.eventObject?.optionLoaded && cur.eventObject?.optionLoaded(modelRef, cur, instance?.proxy)
      }
      return cur
    }
    const onChange = (formModel: Fields, formItem: FormItemType) => {
      emit("change", formModel, formItem)
    }
    const getFormItemStyle = (formItem: FormItemType) => {
      const style: { [key: string]: string } = {
        maxWidth: ((formItem.span && (100 * formItem.span) / 24) || "100") + "%",
        flex: typeof attrs.inline == "undefined" ? "0 0 " + (100 * (formItem.span || 24)) / 24 + "%" : "",
      }
      if (attrs.gutter) {
        style.paddingLeft = attrs.gutter + "px"
        style.paddingRight = attrs.gutter + "px"
      }
      if (sFormSchema.value.gutter) {
        style.paddingLeft = sFormSchema.value.gutter + "px"
        style.paddingRight = sFormSchema.value.gutter + "px"
      }

      return style
    }
    const getFormStyle = computed(() => {
      const style: { [key: string]: string } = {}
      if (attrs.gutter) {
        style.marginLeft = -Number(attrs.gutter || "") + "px"
        style.marginRight = -Number(attrs.gutter || "") + "px"
      }
      return style
    })
    const getFormItemProps = (formItem: FormItemType) => {
      if (formItem.formItemProps) {
        if (formItem.formItemProps instanceof Function) {
          return formItem.formItemProps(modelRef, formItem)
        }
        const { ...attrs } = formItem.formItemProps
        return attrs
      }
      return {}
    }

    return {
      modelRef,
      schemaFormRef,
      rulesRef,
      schemaItems,
      sFormSchema,
      getFormItemStyle,
      getFormItemProps,
      getFormStyle,
      validate,
      loadOptions,
      onChange,
      getForm: () => {
        return getForm(modelRef)
      },
    }
  },
})
</script>
