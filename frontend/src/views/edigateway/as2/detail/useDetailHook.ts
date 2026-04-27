import { Ref } from "vue"
import { ColumnItem, CurdTableProps, FormSchema } from "windingflow-ui"
import Api from "@/api"
import i18n from "@/locales"
import { CreateAs2Cmd } from "edigateway-web/src/api/modules/as2/types"
const { t } = i18n.global

export function useDetailHook() {
  const form = ref<CreateAs2Cmd>({
    as2Id: "",
    name: "",
    as2Alias: "",
    email: "",
    status: 1,
  })
  const route = useRoute()
  const loading = ref(false)
  const getData = () => {
    const route = useRoute()
    loading.value = true
    Api.as2
      .detail({ as2Id: route.query.as2Id })
      .then((resp: any) => {
        for (const i in form.value) {
          form.value[i] = resp.data[i]
        }
        form.value.uid = resp.data.uid
      })
      .finally(() => (loading.value = false))
  }
  const formSchema: Ref<FormSchema> = ref({
    formItem: [
      {
        label: "my_as2_id",
        prop: "as2Id",
        labelWidth: 120,
        props: { disabled: !!route.query.as2Id },
        type: "input",
        span: 8,
      },
      { label: "my_name", prop: "name", labelWidth: 120, type: "input", span: 8 },
      { label: "", type: "empty", span: 8 },
      { label: "my_as2_alias", prop: "as2Alias", labelWidth: 120, type: "input", span: 8 },
      { label: "my_email", prop: "email", labelWidth: 120, type: "input", span: 8 },
      { label: "", type: "empty", span: 8 },
      {
        label: "status",
        prop: "status",
        labelWidth: 120,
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
      as2Id: [{ required: true, message: t("common.msg.required", ["my_as2_id"]), trigger: "blur" }],
      name: [{ required: true, message: t("common.msg.required", ["my_name"]), trigger: "blur" }],
      alias: [{ required: true, message: t("common.msg.required", ["my_as2_alias"]), trigger: "blur" }],
      email: [{ required: true, message: t("common.msg.required", ["my_email"]), trigger: "blur" }],
    },
  })
  const exclusiveStartKey = ref({})
  const table = ref<CurdTableProps<any>>({
    columns: getColumns(),
    data: [],
    pageOptions: { size: 100 },
    option: { hideMenuAdd: true, hideOperation: true },
    fetchData: ({ listQuery }) => {
      return new Promise<any>((resolve, reject) => {
        const params: any = { limit: listQuery.size, myAs2Id: route.query.as2Id }
        const opt = encodeURIComponent(btoa(JSON.stringify(params)))
        Api.partnership.page({ req: opt }).then((resp: any) => {
          exclusiveStartKey.value = resp.data.exclusiveStartKey
          resolve({
            list: resp.data.records,
          })
        })
      })
    },
  })
  function getColumns(): ColumnItem<any>[] {
    return [
      { label: "my_as2_id", prop: "myAs2Id", minWidth: 200 },
      { label: "my_name", prop: "myName", minWidth: 150 },
      { label: "partner_as2_id", prop: "partnerAs2Id", minWidth: 200 },
      { label: "partner_name", prop: "partnerName", minWidth: 200 },
    ]
  }
  return {
    form,
    formSchema,
    table,
    getData,
    loading,
  }
}
