import { Ref } from "vue"
import { FormSchema } from "windingflow-ui"
import Api from "@/api"

export function useFormHook() {
  const route = useRoute()
  const loading = ref(false)
  const as2List = ref<any[]>([])
  const partnerList = ref<any[]>([])
  const autoPrivateKeyAlias = ref("")
  const form: any = ref({
    myAs2Id: route.query.myAs2Id || "",
    partnerAs2Id: route.query.partnerAs2Id || "",
    password: "",
    privateKeyAlias: "",
    certificate: "",
    alias: (route.query.alias as string) || "",
  })

  const syncAliasByPartner = (formModel: any) => {
    const partner = partnerList.value.find((item: any) => item.as2Id === formModel.partnerAs2Id)
    if (partner) {
      formModel.alias = partner.as2Alias || ""
    }
  }

  const syncPrivateKeyAliasByAs2 = (formModel: any) => {
    const as2 = as2List.value.find((item: any) => item.as2Id === formModel.myAs2Id)
    if (!as2) return
    const suggestedAlias = as2.as2Alias || as2.as2Id || ""
    if (!suggestedAlias) return
    const currentAlias = formModel.privateKeyAlias || ""
    if (!currentAlias || currentAlias === autoPrivateKeyAlias.value) {
      formModel.privateKeyAlias = suggestedAlias
      autoPrivateKeyAlias.value = suggestedAlias
    }
  }

  const formSchema: Ref<FormSchema> = ref({
    formItem: [
      {
        label: "my_as2_id",
        prop: "myAs2Id",
        type: "select",
        props: { disabled: route.query.myAs2Id },
        asyncOptions: async () => {
          const opt = encodeURIComponent(btoa(JSON.stringify({ limit: 100 })))
          const res = await Api.as2.page({ req: opt })
          as2List.value = res.data?.records || []
          return as2List.value.map((a: any) => ({ label: a.name, value: a.as2Id }))
        },
        eventObject: {
          change(formModel) {
            syncPrivateKeyAliasByAs2(formModel)
          },
        },
        span: 8,
      },
      { label: "", type: "empty", span: 16 },
      {
        label: "partner_as2_id",
        prop: "partnerAs2Id",
        type: "select",
        props: { disabled: route.query.partnerAs2Id },
        asyncOptions: async () => {
          const opt = encodeURIComponent(btoa(JSON.stringify({ limit: 100 })))
          const res = await Api.partner.page({ req: opt })
          partnerList.value = res.data?.records || []
          return partnerList.value.map((a: any) => ({ label: a.name, value: a.as2Id }))
        },
        eventObject: {
          change(formModel) {
            syncAliasByPartner(formModel)
          },
        },
        span: 8,
      },
      { label: "", type: "empty", span: 16 },
      { label: "password", prop: "password", type: "input", span: 8, props: { disabled: route.query.type === "1", type: "password", showPassword: true } },
      { label: "", type: "empty", span: 16 },
      { label: "privateKeyAlias", prop: "privateKeyAlias", type: "input", span: 8, props: { disabled: route.query.type === "1" } },
      { label: "", type: "empty", span: 16 },
      { label: "Your Certificate (Optional)", prop: "yourCertificate", type: "slot", slotName: "yourCertificate" },
    ],
    labelWidth: 150,
  })

  const formSchema1: Ref<FormSchema> = ref({
    formItem: [
      { label: "alias", prop: "alias", type: "input", props: { disabled: route.query.partnerAs2Id }, span: 8 },
      { label: "", type: "empty", span: 16 },
      { label: "certificate", type: "slot", prop: "certificate", slotName: "certificate", span: 8, formItemProps: { style: "" } },
    ],
  })
  const getData = () => {
    loading.value = true
    Api.cert
      .detail({ myAs2Id: route.query.myAs2Id, partnerAs2Id: route.query.partnerAs2Id })
      .then((resp) => {
        form.value = {
          myAs2Id: resp.data.myAs2Id,
          partnerAs2Id: resp.data.partnerAs2Id,
          password: resp.data.password,
          privateKeyAlias: resp.data.privateKeyAlias,
          certificate: "",
          alias: resp.data.partnerAlias,
          uid: resp.data.uid,
        }
        autoPrivateKeyAlias.value = resp.data.privateKeyAlias || ""
      })
      .finally(() => (loading.value = false))
  }

  if (route.query.partnerAs2Id && route.query.type !== "1" && !form.value.alias) {
    Api.partner.detail({ as2Id: route.query.partnerAs2Id as string }).then((resp: any) => {
      if (resp?.data?.as2Alias) {
        form.value.alias = resp.data.as2Alias
      }
    })
  }

  if (route.query.myAs2Id && route.query.type !== "1" && !form.value.privateKeyAlias) {
    Api.as2.detail({ as2Id: route.query.myAs2Id as string }).then((resp: any) => {
      const suggestedAlias = resp?.data?.as2Alias || resp?.data?.as2Id || ""
      if (suggestedAlias) {
        form.value.privateKeyAlias = suggestedAlias
        autoPrivateKeyAlias.value = suggestedAlias
      }
    })
  }

  return {
    form,
    formSchema,
    formSchema1,
    getData,
    loading,
  }
}
