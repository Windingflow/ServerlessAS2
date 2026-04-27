import { Ref } from "vue"
import { ColumnItem, CurdTableProps, FormSchema } from "windingflow-ui"
import Api from "@/api"

export function useDetailHook() {
  const route = useRoute()
  const form = ref({
    as2Id: "",
    name: "",
    alias: "",
    email: "",
    status: 1,
  })
  const loading = ref(false)
  const getData = () => {
    const route = useRoute()
    loading.value = true
    Api.partner
      .detail({ as2Id: route.query.as2Id })
      .then((resp: any) => {
        form.value = { ...resp.data }
      })
      .finally(() => (loading.value = false))
  }
  const formSchema: Ref<FormSchema> = ref({
    formItem: [
      { label: "partner_as2_id", prop: "as2Id", labelWidth: 150, props: { disabled: route.query.as2Id }, type: "input", span: 8 },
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
  })

  const table = ref<CurdTableProps<any>>({
    columns: getColumns(),
    data: [],
    pageOptions: { size: 100 },
    option: { hideMenuAdd: true, hideOperation: true },
    fetchData: ({ listQuery }) => {
      return new Promise<any>((resolve, reject) => {
        const params: any = { limit: listQuery.size, partnerAs2Id: route.query.as2Id }
        const opt = encodeURIComponent(btoa(JSON.stringify(params)))
        Api.partnership
          .page({ req: opt })
          .then((resp: any) => {
            resolve({
              list: resp.data.records,
            })
          })
          .catch((err) => reject(err))
      })
    },
  })
  function getColumns(): ColumnItem<any>[] {
    return [
      { label: "partner_as2_id", prop: "partnerAs2Id", minWidth: 200 },
      { label: "partner_name", prop: "partnerName", minWidth: 200 },
      { label: "as2_id", prop: "myAs2Id", minWidth: 200 },
      { label: "name", prop: "myName", minWidth: 150 },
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
