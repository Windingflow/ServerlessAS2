import Api from "@/api"
import dayjs from "dayjs"
import { ColumnItem, CurdTableProps } from "windingflow-ui"

export function useTableHook() {
  const paramsMap = ref<any>({})
  const tableRef = ref()
  const searchQuery = ref<any>({})
  const searchParams = ref({ limit: 10, page: 1 })
  // 状态列表和样式处理 - 与 Send File 页面保持一致
  const statusList = [
    { label: "Normal", value: 1 },
    { label: "Wait to Decrypt EDI", value: 11 },
    { label: "Decrypt EDI Successfully", value: 12 },
    { label: "Save Decrypt EDI to S3 Successfully", value: 13 },
    { label: "Create EDI to S3 Successfully", value: 14 },
    { label: "Send MDN Successfully", value: 15 },
    { label: "Waiting to Encrypt", value: 21 },
    { label: "Original File Saved", value: 22 },
    { label: "Encryption Success", value: 23 },
    { label: "Send Success", value: 24 },
    { label: "MDN Received", value: 25 },
    { label: "MDN Saved", value: 26 },
    { label: "Decryption Failed", value: 31 },
    { label: "Decrypt MDN Error", value: 32 },
    { label: "Encryption Failed", value: 41 },
    { label: "Encrypt MDN Error", value: 42 },
    { label: "Send Failed", value: 52 },
    { label: "Parse EDI Successfully", value: 60 },
    { label: "Parse EDI Error", value: 61 },
    { label: "Transform to EDI Successfully", value: 70 },
    { label: "Transform to EDI Partnership Not Exists", value: 71 },
    { label: "Transform to EDI Error", value: 72 },
    { label: "Partnership Not Found", value: 91 },
    { label: "AS2 Exception", value: 92 },
    { label: "Unknown Status", value: 99 },
    { label: "AS2 Exception", value: 999 },
  ]

  // 状态类型判断函数 - 与 Send File 页面保持一致
  const getStatusType = (status: number) => {
    if (status >= 20 && status < 30) return 'success'
    if (status >= 30 && status < 90) return 'danger'
    if (status >= 90) return 'danger'
    return 'info'
  }

  // 状态文本获取函数 - 与 Send File 页面保持一致
  const getStatusText = (status: number) => {
    const statusMap: { [key: number]: string } = {
      1: 'Normal',
      11: 'Wait to Decrypt EDI',
      12: 'Decrypt EDI Successfully',
      13: 'Save Decrypt EDI to S3 Successfully',
      14: 'Create EDI to S3 Successfully',
      15: 'Send MDN Successfully',
      21: 'Waiting to Encrypt',
      22: 'Original File Saved',
      23: 'Encryption Success',
      24: 'Send Success',
      25: 'MDN Received',
      26: 'MDN Saved',
      31: 'Decryption Failed',
      32: 'Decrypt MDN Error',
      41: 'Encryption Failed',
      42: 'Encrypt MDN Error',
      52: 'Send Failed',
      60: 'Parse EDI Successfully',
      61: 'Parse EDI Error',
      70: 'Transform to EDI Successfully',
      71: 'Transform to EDI Partnership Not Exists',
      72: 'Transform to EDI Error',
      91: 'Partnership Not Found',
      92: 'AS2 Exception',
      99: 'Unknown Status',
      999: 'AS2 Exception'
    }
    return statusMap[status] || 'Unknown Status'
  }
  const table = ref<CurdTableProps<any>>({
    columns: getColumns(),
    data: [],
    option: { hideOperation: true, hideMenuAdd: true },
    fetchData: ({}) => {
      return new Promise((resolve, reject) => {
        if (searchParams.value.page === 1) {
          paramsMap.value = {}
          if (!paramsMap.value[searchParams.value.page]) {
            const [start = "", end = ""] = searchQuery.value?.gmtCreate || []
            paramsMap.value[searchParams.value.page] = { limit: searchParams.value.limit, start: start ? dayjs(start).valueOf() : undefined, end: end ? dayjs(end).valueOf() : undefined, status: searchQuery.value?.status || undefined, id: searchQuery.value?.id, myAs2Id: searchQuery.value?.myAs2Id }
          }
        }
        const params = paramsMap.value[searchParams.value.page]
        if (params?.status === "") {
          params.status = undefined
        }
        const opt = encodeURIComponent(btoa(JSON.stringify(params)))
        Api.tracklog
          .page({ req: opt })
          .then((resp: any) => {
            if (!paramsMap.value[searchParams.value.page + 1]) {
              paramsMap.value[searchParams.value.page + 1] = {
                limit: searchParams.value.limit,
                ...searchQuery.value,
                exclusiveStartKey: resp.data.exclusiveStartKey,
              }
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
        label: "id",
        prop: "id",
        minWidth: 180,
      },
      {
        label: "MyAs2Id",
        prop: "myAs2Id",
        minWidth: 150,
      },
      {
        label: "Partner As2 Id",
        prop: "partnerAs2Id",
        minWidth: 130,
      },
      {
        label: "status",
        prop: "status",
        minWidth: 160,
      },
      {
        label: "createDate",
        prop: "gmtCreate",
        minWidth: 150,
        formatter: (row) => dayjs(row.gmtCreate).format("YYYY-MM-DD HH:mm:ss"),
      },
      {
        label: "updateDate",
        prop: "gmtModified",
        minWidth: 150,
        formatter: (row) => dayjs(row.gmtModified).format("YYYY-MM-DD HH:mm:ss"),
      },
      {
        label: "Operation",
        prop: "operation",
        width: 350,
      },
    ]
  }
  return {
    table,
    tableRef,
    searchParams,
    paramsMap,
    statusList,
    searchQuery,
    getStatusType,
    getStatusText,
  }
}
