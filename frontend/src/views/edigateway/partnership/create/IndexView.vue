<template>
  <DetailHeader :title="title">
    <template #right>
      <el-button type="primary" link @click="save">Save</el-button>
    </template>
  </DetailHeader>
  <el-main>
    <div v-loading="loading" class="white-box">
      <CurdForm v-loading="myAs2Loading" ref="curdFormRef" v-model="form" :form-schema="formSchema1" gutter="15" />
      <div class="line"></div>
      <CurdForm ref="curdFormRef" v-model="form" :form-schema="formSchema2" gutter="15">
        <template #certificate>
          <div v-loading="certLoading">{{ certValue?.publicKeyCertUrl || "There is currently no associated certificate" }}</div>
          <div class="edit-btn">
            <span class="click-text">Please click on </span><el-button type="primary" link @click="editCert">{{ certValue?.publicKeyCertUrl ? "Edit" : "Create" }}</el-button>
            <el-button v-if="certValue?.publicKeyCertUrl" type="primary" link @click="downloadPublicKey">Download PublicKey</el-button>
          </div>
        </template>
      </CurdForm>
      <div class="line"></div>
      <div class="schema-main">
        <div class="parse-status">
          <el-form-item label="Parse">
            <el-tag type="info">Disable</el-tag>
          </el-form-item>
          <div class="parse-note">
            <span>parse option is only available in the commercial version, click </span>
            <a href="https://www.windingflow.com" target="_blank" rel="noopener noreferrer">here</a>
            <span> to know more details.</span>
          </div>
        </div>
      </div>
      <CurdForm ref="curdFormRef" v-model="form" :form-schema="formSchema3" gutter="15" />
    </div>
  </el-main>
</template>
<script lang="ts" setup>
import { DetailHeader } from "windingflow-ui/components/layout"
import { useFormHook } from "./useFormHook"
import Api from "@/api"
import { ElMessage } from "element-plus"

const { form, formSchema1, formSchema2, formSchema3, curdFormRef, getPartnerShipData, loading } = useFormHook()
const router = useRouter()
const route = useRoute()
const title = route.query.myAs2Id && route.query.partnerAs2Id ? "Edit PartnerShip" : "Create PartnerShip"
const certValue = ref<any>({})
const certLoading = ref(false)
const myAs2Loading = ref(false)

if (route.query.myAs2Id && route.query.partnerAs2Id) {
  getPartnerShipData()
}

watch([() => form.value.myAs2Id, () => form.value.partnerAs2Id], () => {
  if (form.value.myAs2Id && form.value.partnerAs2Id) {
    certLoading.value = true
    Api.cert
      .detail({ myAs2Id: form.value.myAs2Id, partnerAs2Id: form.value.partnerAs2Id })
      .then((resp: any) => {
        if (!route.query.myAs2Id || !route.query.partnerAs2Id) {
          form.value.cert = ""
        }
        if (resp.data) {
          certValue.value = resp.data
        } else {
          certValue.value = {}
        }
      })
      .finally(() => (certLoading.value = false))
  }
})

const triggerDownload = async (url: string, filename: string) => {
  try {
    const response = await fetch(url)
    if (!response.ok) {
      throw new Error("Download request failed")
    }
    const blob = await response.blob()
    const blobUrl = URL.createObjectURL(blob)
    const link = document.createElement("a")
    link.href = blobUrl
    link.download = filename
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    URL.revokeObjectURL(blobUrl)
  } catch {
    const link = document.createElement("a")
    link.href = url
    link.download = filename
    link.target = "_blank"
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
  }
}

const downloadPublicKey = async () => {
  const params = {
    bucketName: certValue.value.bucketName,
    key: certValue.value.publicKeyCertUrl,
  }
  const opt = encodeURIComponent(btoa(JSON.stringify(params)))
  try {
    const resp: any = await Api.tracklog.preSignedUrl({ req: opt })
    const filename = certValue.value.publicKeyCertUrl?.split("/").pop() || `${form.value.myAs2Id}-${form.value.partnerAs2Id}.cer`
    await triggerDownload(resp.data, filename)
  } catch {
    ElMessage.error("Unable to download public key")
  }
}

const editCert = () => {
  if (!form.value.partnerAs2Id) {
    ElMessage.error("Please select partner_as2")
    return false
  }
  router.push({
    path: "/edigateway/cert/create",
    query: {
      myAs2Id: form.value.myAs2Id,
      partnerAs2Id: form.value.partnerAs2Id,
      alias: form.value.partnerAs2Alias || "",
      type: certValue.value?.publicKeyCertUrl ? "1" : "2",
    },
  })
}

const getData = () => {
  myAs2Loading.value = true
  Api.as2
    .detail({ as2Id: route.query.myAs2Id })
    .then((resp: any) => {
      form.value = {
        ...form.value,
        myAs2Id: resp.data.as2Id,
        myName: resp.data.name,
        myAs2Alias: resp.data.as2Alias,
        myAs2Email: resp.data.email,
      }
    })
    .finally(() => (myAs2Loading.value = false))
}

if ((!route.query.myAs2Id && route.query.partnerAs2Id) || (route.query.myAs2Id && !route.query.partnerAs2Id)) {
  getData()
}

const save = () => {
  const { cert, ...opt } = form.value
  const codeList = opt.schema.map((item: any) => {
    return {
      name: item.name,
      code: item.code,
      partnerId: item.partnerId,
    }
  })
  const params = {
    ...opt,
    enableParse: false,
    schema: JSON.stringify(codeList),
  }
  const api = route.query.myAs2Id && route.query.partnerAs2Id ? Api.partnership.update : Api.partnership.create
  curdFormRef.value.validate((valid: any) => {
    if (!valid) return false
    api(params).then(() => {
      const successMessage = certValue.value?.publicKeyCertUrl ? "Save Successful" : "Save Successful. Please create certificate before sending files."
      ElMessage.success(successMessage)
      router.back()
    })
  })
}
</script>
<style lang="scss" scoped>
.white-box {
  background: var(--el-bg-color);
  border-radius: 24px;
  padding: 24px 32px;
  .edit-btn {
    margin-left: 20px;
    display: flex;
    .click-text {
      padding-right: 10px;
    }
  }
  .line {
    border-bottom: 1px solid #d9d9d9;
    margin: 30px 0;
  }
  .box-title {
    font-size: 20px;
    font-weight: 700;
    padding-bottom: 20px;
  }
  .add-partnership {
    float: right;
  }
  + .white-box {
    margin-top: 32px;
  }
  .schema-main {
    .parse-status {
      margin-bottom: 20px;
      .parse-note {
        margin-top: 8px;
      }
      a {
        color: var(--el-color-primary);
        text-decoration: underline;
      }
    }
  }
}
</style>
