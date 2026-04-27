import { Ref } from "vue"
import { FormSchema } from "windingflow-ui"
import Api from "@/api"
import i18n from "@/locales"
const { t } = i18n.global

const list = ref([
  { label: 1, value: 1 },
  { label: 2, value: 2 },
])

const contentTransferEncodingOptions = [
  { label: "binary", value: "binary" },
  { label: "base64", value: "base64" },
]

const encryptOptions = [
  { label: "3des", value: "3des" },
  { label: "cast5", value: "cast5" },
  { label: "rc2_cdc", value: "rc2_cdc" },
  { label: "aes128", value: "aes128" },
  { label: "aes192", value: "aes192" },
  { label: "aes256", value: "aes256" },
]

const signOptions = [
  { label: "md2", value: "md2" },
  { label: "md5", value: "md5" },
  { label: "sha1", value: "sha1" },
  { label: "sha224", value: "sha224" },
  { label: "sha256", value: "sha256" },
  { label: "sha384", value: "sha384" },
  { label: "sha512", value: "sha512" },
]

export function useFormHook() {
  const schemaList = ref([])
  const code = ref("")
  const autoSubject = ref("")
  const curdFormRef = ref()
  const route = useRoute()
  const as2List = ref([])
  const partnerList = ref([])
  const loading = ref(false)

  const buildDefaultSubject = (myAs2Id: string, partnerAs2Id: string) => {
    if (!myAs2Id || !partnerAs2Id) {
      return ""
    }
    return `AS2 Message from ${myAs2Id} to ${partnerAs2Id}`
  }

  const applyDefaultSubject = (formModel: any) => {
    const defaultSubject = buildDefaultSubject(formModel.myAs2Id, formModel.partnerAs2Id)
    if (!defaultSubject) {
      return
    }
    const currentSubject = formModel.subject || ""
    if (!currentSubject || currentSubject === autoSubject.value) {
      formModel.subject = defaultSubject
      autoSubject.value = defaultSubject
    }
  }

  const form = ref({
    myAs2Id: "",
    partnerAs2Id: "",
    myName: "",
    tenantId: "",
    appId: "",
    uid: "",
    partnerName: "",
    myAs2Alias: "",
    partnerAs2Alias: "",
    myAs2Email: "",
    partnerAs2Email: "",
    as2Url: "",
    contentTransferEncoding: "",
    compression: "",
    subject: "",
    as2MdnTo: "",
    as2MdnOptions: "",
    as2ReceiptOption: "",
    encrypt: "",
    sign: "",
    resendMaxRetries: "",
    preventCanonicalizationForMic: "",
    renameDigestToOldName: "",
    removeCmsAlgorithmProtectionAttrib: "",
    cert: "",
    schema: [],
    enableParse: false,
  })
  const formSchema1: Ref<FormSchema> = ref({
    formItem: [
      {
        label: "my_as2",
        prop: "myAs2Id",
        type: "select",
        props: { disabled: !!route.query.myAs2Id },
        span: 8,
        asyncOptions: async () => {
          const opt = encodeURIComponent(btoa(JSON.stringify({ limit: 100 })))
          const res = await Api.as2.page({ req: opt })
          as2List.value = res.data.records
          return res.data.records.map((a: any) => ({ label: a.name, value: a.as2Id }))
        },
        eventObject: {
          change(formModel) {
            const current: any = as2List.value.find((item: any) => item.as2Id === formModel.myAs2Id)
            formModel.myName = current.name
            formModel.myAs2Alias = current.as2Alias
            formModel.myAs2Email = current.email
            applyDefaultSubject(formModel)
          },
        },
      },
      { label: "", type: "empty", span: 16 },
      { label: "my_name", prop: "myName", type: "value", span: 8 },
      { label: "my_alias", prop: "myAs2Alias", type: "value", span: 8 },
      { label: "", type: "empty", span: 8 },
      { label: "my_email", type: "value", prop: "myAs2Email", span: 8 },
    ],
  })

  const formSchema2: Ref<FormSchema> = ref({
    formItem: [
      {
        label: "partner_as2",
        prop: "partnerAs2Id",
        type: "select",
        span: 8,
        props: { disabled: !!route.query.partnerAs2Id },
        asyncOptions: async () => {
          const opt = encodeURIComponent(btoa(JSON.stringify({ limit: 100 })))
          const res = await Api.partner.page({ req: opt })
          partnerList.value = res.data.records
          return res.data?.records?.map((a: any) => ({ label: a.name, value: a.as2Id })) || []
        },
        eventObject: {
          change(formModel) {
            const current: any = partnerList.value.find((item: any) => item.as2Id === formModel.partnerAs2Id)
            formModel.partnerName = current.name
            formModel.partnerAs2Alias = current.as2Alias
            formModel.partnerAs2Email = current.email
            applyDefaultSubject(formModel)
          },
        },
      },
      { label: "", type: "empty", span: 16 },
      { label: "partner_name", prop: "partnerName", type: "value", span: 8 },
      { label: "partner_alias", prop: "partnerAs2Alias", type: "value", span: 8 },
      { label: "", type: "empty", span: 8 },
      { label: "partner_email", type: "value", prop: "partnerAs2Email", span: 8 },
      { label: "certificate", type: "input", prop: "certificate", span: 24 },
    ],
    rules: {
      partnerAs2Id: [{ required: true, message: t("common.msg.required", ["partner_as2"]) }],
    },
  })

  // const getSchemaList = async () => {
  //   if (!code.value) {
  //     return []
  //   }
  //   const params = {
  //     limit: 10,
  //     code: code.value,
  //   }
  //   const opt = encodeURIComponent(btoa(JSON.stringify(params)))
  //   const res = await Api.partnership.schemaList({ req: opt })
  //   schemaList.value = res
  //   return res.records.map((item: any) => {
  //     return {
  //       label: item.name,
  //       value: item.name,
  //     }
  //   })
  // }

  const formSchema3: Ref<FormSchema> = ref({
    formItem: [
      { label: "as2_url", prop: "as2Url", type: "input", span: 10 },
      { label: "", type: "empty", span: 14 },
      { label: "contentTransferEncoding", prop: "contentTransferEncoding", options: contentTransferEncodingOptions, type: "select", span: 8 },
      { label: "encrypt", prop: "encrypt", type: "select", options: encryptOptions, span: 8 },
      { label: "", type: "empty", span: 8 },
      { label: "subject", type: "input", prop: "subject", span: 10 },
      { label: "", type: "empty", span: 14 },
      { label: "sign", type: "select", prop: "sign", options: signOptions, span: 8 },
      { label: "", type: "empty", span: 16 },
      { label: "as2MdnTo", prop: "as2MdnTo", type: "input", span: 8 },
      { label: "", type: "empty", span: 16 },
    ],
    rules: {
      as2Url: [{ required: true, message: "" }],
      contentTransferEncoding: [{ required: true, message: "" }],
      encrypt: [{ required: true, message: "" }],
      subject: [{ required: true, message: "" }],
      sign: [{ required: true, message: "" }],
      as2MdnTo: [{ required: true, message: "" }],
    },
  })

  const formSchema4: Ref<FormSchema> = ref({
    formItem: [
      { label: "eleDelimiter", prop: "eleDelimiter", value: "*", type: "input", span: 10 },
      { label: "", type: "empty", span: 14 },
      { label: "segDelimiter", prop: "segDelimiter", value: "~", type: "input", span: 10 },
    ],
    labelWidth: 120,
  })

  const getPartnerShipData = () => {
    const route = useRoute()
    loading.value = true
    Api.partnership
      .detail({ myAs2Id: route.query.myAs2Id, partnerAs2Id: route.query.partnerAs2Id })
      .then((resp) => {
        form.value = { ...resp.data, cert: "1", enableParse: false }
        form.value.schema = JSON.parse(resp.data.schema)
        autoSubject.value = form.value.subject || ""
      })
      .finally(() => (loading.value = false))
  }

  return {
    form,
    formSchema1,
    formSchema2,
    formSchema3,
    formSchema4,
    curdFormRef,
    getPartnerShipData,
    loading,
    schemaList,
    code,
  }
}
