import { CurdTableProps, ColumnItem } from "windingflow-ui"
import { Purchase } from "windingflow-ui/utils/types/entities"
import Api from "@/api"
import i18n from "@/locales"

const { t } = i18n.global
export function useTableHook() {
  const paramsMap = ref<any>({})
  const tableRef = ref()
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
            paramsMap.value[searchParams.value.page] = { limit: searchParams.value.limit, as2Id: listQuery.as2Id, status: listQuery.status }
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
          paramsMap.value[searchParams.value.page] = { limit: searchParams.value.limit, as2Id: listQuery.as2Id, status: listQuery.status }
        }

        const params = paramsMap.value[searchParams.value.page]
        const opt = encodeURIComponent(btoa(JSON.stringify(params)))
        Api.as2
          .page({ req: opt })
          .then((resp: any) => {
            if (!paramsMap.value[searchParams.value.page + 1]) {
              paramsMap.value[searchParams.value.page + 1] = { limit: searchParams.value.limit, as2Id: listQuery.as2Id || "", status: listQuery.status, exclusiveStartKey: resp.data.exclusiveStartKey }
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

function getColumns(): ColumnItem<Purchase>[] {
  return [
    {
      label: "My As2 Id",
      prop: "as2Id",
      filter: {
        type: "input",
        props: {
          placeholder: "Search By myAs2Id",
        },
      },
    },
    { label: "My AS2 Name", prop: "name" },
    {
      label: "status",
      prop: "status",
      // filter: {
      //   type: "select",
      //   label: "",
      //   sortIndex: 11,
      //   props: {},
      //   options: [
      //     { label: "On", value: 1 },
      //     { label: "Off", value: 0 },
      //   ],
      // },
    },
  ]
}
