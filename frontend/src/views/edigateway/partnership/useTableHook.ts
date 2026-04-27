import { ColumnItem, CurdTableProps } from "windingflow-ui"
import Api from "@/api"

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
            paramsMap.value[searchParams.value.page] = { limit: searchParams.value.limit, myAs2Id: listQuery.myAs2Id }
          }
        }
        if (as2Id.value !== listQuery.myAs2Id) {
          initAs2Id.value = true
        }
        if (initAs2Id.value && as2Id.value !== listQuery.myAs2Id) {
          as2Id.value = listQuery.myAs2Id
          initAs2Id.value = false
          paramsMap.value = {}
          searchParams.value.page = 1
          paramsMap.value[searchParams.value.page] = { limit: searchParams.value.limit, myAs2Id: listQuery.myAs2Id }
        }
        const params = paramsMap.value[searchParams.value.page]
        const opt = encodeURIComponent(btoa(JSON.stringify(params)))
        Api.partnership
          .page({ req: opt })
          .then((resp: any) => {
            if (!paramsMap.value[searchParams.value.page + 1]) {
              paramsMap.value[searchParams.value.page + 1] = { limit: searchParams.value.limit, myAs2Id: listQuery.myAs2Id || "", exclusiveStartKey: resp.data.exclusiveStartKey }
            }
            resolve({
              list: resp.data.records,
            })
          })
          .catch(() => reject(false))
      })
    },
  })
  function getColumns(): ColumnItem<any>[] {
    return [
      {
        label: "my As2 Id",
        prop: "myAs2Id",
        filter: {
          type: "input",
          props: {
            placeholder: "Search By myAs2Id",
          },
        },
      },
      {
        label: "my Name",
        prop: "myName",
      },
      {
        label: "partner As2 Id",
        prop: "partnerAs2Id",
      },
      {
        label: "partner Name",
        prop: "partnerName",
      },
    ]
  }
  return {
    table,
    tableRef,
    searchParams,
    paramsMap,
  }
}
