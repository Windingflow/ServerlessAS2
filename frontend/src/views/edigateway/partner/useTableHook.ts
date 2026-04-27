import { CurdTableProps, ColumnItem } from "windingflow-ui"
import Api from "@/api"
import i18n from "@/locales"

const { t } = i18n.global
export function useTableHook() {
  const tableRef = ref()
  const paramsMap = ref<any>({})
  const initAs2Id = ref(true)
  const as2Id = ref("")
  const searchParams = ref({ limit: 10, page: 1 })
  const table = ref<CurdTableProps<any>>({
    columns: getColumns(),
    data: [],
    option: { hideOperation: true, hideMenuAdd: true },
    fetchData: ({ listQuery }) => {
      return new Promise((resolve, reject) => {
        if (searchParams.value.page === 1) {
          if (!paramsMap.value[searchParams.value.page]) {
            paramsMap.value[searchParams.value.page] = { limit: searchParams.value.limit, as2Id: listQuery.as2Id }
          }
        }
        if (as2Id.value !== listQuery.as2Id) {
          initAs2Id.value = true
        }
        if (initAs2Id.value && as2Id.value !== listQuery.as2Id) {
          as2Id.value = listQuery.as2Id
          initAs2Id.value = false
          paramsMap.value = {}
          searchParams.value.page = 1
          paramsMap.value[searchParams.value.page] = { limit: searchParams.value.limit, as2Id: listQuery.as2Id }
        }

        const params = paramsMap.value[searchParams.value.page]
        const opt = encodeURIComponent(btoa(JSON.stringify(params)))
        Api.partner
          .page({ req: opt })
          .then((resp: any) => {
            if (!paramsMap.value[searchParams.value.page + 1]) {
              paramsMap.value[searchParams.value.page + 1] = { limit: searchParams.value.limit, as2Id: listQuery.as2Id || "", exclusiveStartKey: resp.data.exclusiveStartKey }
            }
            resolve({
              list: resp.data.records,
            })
          })
          .catch(() => reject(false))
      })
    },
  })
  return {
    table,
    searchParams,
    tableRef,
    paramsMap,
  }
}

function getColumns(): ColumnItem<any>[] {
  return [
    {
      label: "partner As2 Id",
      prop: "as2Id",
      filter: {
        type: "input",
        props: {
          placeholder: "Search By partnerAs2Id",
        },
      },
    },
    { label: "partner Name", prop: "name" },
    {
      label: "status",
      prop: "status",
      filter: {
        type: "select",
        label: "",
        sortIndex: 11,
        props: {},
        options: [
          { label: "On", value: 1 },
          { label: "Off", value: 0 },
        ],
      },
    },
  ]
}
