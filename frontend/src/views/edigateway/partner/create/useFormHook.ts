import { Ref } from "vue"
import { FormSchema } from "windingflow-ui"
import i18n from "@/locales"

const { t } = i18n.global
export function useFormHook() {
  const curdFormRef = ref()
  const form = ref({
    as2Id: "",
    name: "",
    as2Alias: "",
    email: "",
    status: 1,
  })
  const formSchema: Ref<FormSchema> = ref({
    formItem: [
      { label: "partner_as2_id", prop: "as2Id", labelWidth: 150, type: "input", span: 8 },
      { label: "partner_name", prop: "name", labelWidth: 120, type: "input", span: 8 },
      { label: "", type: "empty", span: 8 },
      { label: "partner_as2_alias", prop: "as2Alias", labelWidth: 150, type: "input", span: 8 },
      { label: "partner_email", prop: "email", labelWidth: 120, type: "input", span: 8 },
      { label: "", type: "empty", span: 8 },
      {
        label: "status",
        prop: "status",
        labelWidth: 150,
        type: "radio",
        options: [
          { label: "On", value: 1 },
          { label: "Off", value: 0 },
        ],
        props: {
          componentName: "button",
        },
        span: 16,
      },
    ],
    rules: {
      as2Id: [{ required: true, message: t("common.msg.required", ["partner_as2_id"]) }],
      name: [{ required: true, message: t("common.msg.required", ["partner_name"]) }],
      as2Alias: [{ required: true, message: t("common.msg.required", ["partner_as2_alias"]) }],
      email: [{ required: true, message: t("common.msg.required", ["partner_email"]) }],
    },
  })
  return {
    formSchema,
    form,
    curdFormRef,
  }
}
