import { CurdTableProps, ColumnItem } from "windingflow-ui"
import { Purchase } from "windingflow-ui/utils/types/entities"
import Api from "@/api"
import { getEnums } from "windingflow-ui/utils/constant"
import { amount, formatDate } from "windingflow-ui/utils/common"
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
    option: { hideMenuAdd: true, hideOperation: true },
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
        Api.cert
          .page({ req: opt })
          .then((resp) => {
            if (!paramsMap.value[searchParams.value.page + 1]) {
              paramsMap.value[searchParams.value.page + 1] = { limit: searchParams.value.limit, myAs2Id: listQuery.myAs2Id || "", exclusiveStartKey: resp.data.exclusiveStartKey }
            }
            resolve({
              list: resp.data.records,
            })
          })
          .catch((err) => reject(err))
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
      label: "partner As2 Id",
      prop: "partnerAs2Id",
      // filter: {
      //   type: "input",
      //   props: {
      //     placeholder: "Search By outerAs2Id",
      //   },
      // },
    },
    {
      label: "publicKeyUrl",
      prop: "publicKeyCertUrl",
    },
    {
      label: "Actions",
      prop: "actions",
      width: 200,
      slot: true,
    },
  ]
}
