import { Ref, getCurrentInstance } from "vue"
import { ColumnItem } from "./../types"
import { MessageBox } from "windingflow-ui"
import { FormSchema, FormItem, Fields } from "windingflow-ui"
import { ElMessage, ElLoading } from "element-plus"
import i18n from "windingflow-ui/utils/locales"
const { t } = i18n.global

export function useOperationHook(props: any, columns: Ref<ColumnItem[]>) {
  const instance = getCurrentInstance()
  // 添加/编辑
  const create = (row?: any) => {
    const formSchema: FormSchema = {
      formItem: [],
      rules: {},
      labelWidth: "110px",
    }
    const setItem = (a: ColumnItem) => {
      if (!a.form) return
      let formValue: FormItem
      if (a.form instanceof Function) {
        formValue = a.form(a, row)
      } else {
        formValue = a.form
      }
      const { rules, ...formProps } = formValue
      const item: FormItem = {
        span: 24,
        label: a.label,
        prop: a.prop,
        options: a.options,
        asyncOptions: a.asyncOptions,
        ...formProps,
      }
      formSchema.formItem.push(item)
      if (formValue && formValue.rules) {
        if (!formSchema.rules) formSchema.rules = {}
        formSchema.rules[a.prop] = rules
      }
    }
    columns.value.map((a) => {
      if (a.children && a.children.length) {
        for (const i in a.children) {
          a.children[i].form && setItem(a.children[i])
        }
      } else {
        a.form && setItem(a)
      }
    })
    instance?.appContext.config.globalProperties.$formDialog.show({
      title: row ? t("common.opt.edit") : t("common.opt.create"),
      formSchema: formSchema,
      fields: row,
      handleOk: async (modelRef: Fields) => {
        const fun = row ? "fetchEdit" : "fetchCreate"
        return await (props[fun] && props[fun](modelRef, row))
      },
    })
  }

  const remove = (scope: any) => {
    if (props.fetchRemove) {
      MessageBox.confirm({
        title: t("common.opt.delete"),
        message: `<div style="display: flex;">
            <div><i class="iconfont icon-warning" style="color: rgb(234, 88, 12);margin-right: 20px;font-size: 28px;"></i></div>
            <div style="flex: 1">${t("common.msg.deleteConfirm")}</div>
          </div>`,
        confirm: async () => {
          const result = props.fetchRemove(scope.row, scope.$index)
          if (Object.prototype.toString.call(result) == "[object Promise]") {
            result.then((res: any) => {
              if (typeof res == "undefined" || res) {
                ElMessage({ type: "success", message: "Delete Successful" })
              }
            })
          }
        },
      })
    }
  }

  // const startremove = async (scope: any) => {
  //   if (props.fetchRemove) {
  //     const loading = ElLoading.service({ fullscreen: true })
  //     await props.fetchRemove(scope.row, scope.$index).finally(() => {
  //       loading.close()
  //     })
  //     ElMessage({ type: "success", message: "Delete Successful" })
  //   }
  // }
  return {
    create,
    // startremove,
    remove,
  }
}
