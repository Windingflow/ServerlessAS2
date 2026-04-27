<template>
  <DetailHeader :title="title">
    <template #right>
      <div class="header-buttons">
        <el-button type="primary" link @click="save">Save</el-button>
        <el-dropdown v-if="isEditMode" @command="handleDownload" trigger="click">
          <el-button type="success" link :loading="downloading">
            Download <el-icon class="el-icon--right"><arrow-down /></el-icon>
          </el-button>
          <template #dropdown>
            <el-dropdown-menu>
                          <el-dropdown-item command="p12-full">
              <el-icon><Document /></el-icon>
              Complete KeyStore (.p12)
            </el-dropdown-item>
            <el-dropdown-item command="p12-single" v-if="form.partnerAlias">
              <el-icon><Lock /></el-icon>
              Partner Certificate (.p12)
            </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </template>
  </DetailHeader>
  <el-main>
    <div v-loading="loading" class="white-box">
      <CurdForm ref="curdFormRef" v-model="form" :form-schema="formSchema" gutter="15">
        <template #yourCertificate>
          <div class="your-cert-section">
            <el-upload
              id="your-certificate-upload"
              v-model:file-list="certFileList"
              class="upload-demo"
              :auto-upload="false"
              accept=".p12,.pfx"
              @change="(file: any) => fileUpload(file, 'importCertBase64')"
            >
              <el-button type="primary">Import Your Certificate</el-button>
            </el-upload>
            <div class="cert-hint">
              <el-tag type="info" size="small">Optional</el-tag>
              <span class="hint-text">If you have your own certificate, import it here. Otherwise, ServerlessAS2 will automatically generate one for you.</span>
            </div>
            <div class="cert-hint">
              <el-tag size="small">Supported formats</el-tag>
              <span class="hint-text">.p12, .pfx (PKCS#12)</span>
            </div>
          </div>
        </template>
      </CurdForm>
      <div class="line"></div>
      <CurdForm ref="curdFormRef" v-model="form" :form-schema="formSchema1" gutter="15">
        <template #certificate>
          <div class="upload-main">
            <div><img :src="UploadIcon" alt="" /></div>
            <div class="desc">Or drop a file</div>
            <el-upload
              id="certificate-upload"
              v-model:file-list="fileList"
              class="upload-demo"
              :auto-upload="false"
              accept=".cer,.crt,.pem"
              @change="(file: any) => fileUpload(file, 'certificate')"
            >
              <el-button type="primary">Upload Certificate</el-button>
            </el-upload>
            <div class="format-hint">Supported formats: .cer, .crt, .pem</div>
          </div>
        </template>
      </CurdForm>
    </div>
  </el-main>
</template>
<script setup lang="ts">
import { DetailHeader } from "windingflow-ui/components/layout"
import UploadIcon from "../../../../../public/static/images/upload-icon.png"
import { useFormHook } from "./useFormHook"
import Api from "@/api"
import { ElMessage, UploadFile } from "element-plus"
import { Document, Lock, ArrowDown } from '@element-plus/icons-vue'
import { useCertDownload } from "../composables/useCertDownload"
const { form, formSchema, formSchema1, getData, loading } = useFormHook()
const { downloading, downloadP12Certificate } = useCertDownload()
const fileList = ref([])
const certFileList = ref([])
const route = useRoute()
const router = useRouter()

const fileUpload = (file: UploadFile, type: string) => {
  const reader = new FileReader()
  if (file.raw) {
    reader.readAsDataURL(file.raw)
    reader.onload = function () {
      const result = reader.result as string
      form.value[type] = result.replace(/^data:[^;]+;base64,/, "")
    }
  }
}

if (route.query.type === "1") {
  getData()
}

const title = computed(() => {
  return form.value.uid ? "Edit Cert" : "Create Cert"
})

const isEditMode = computed(() => {
  return route.query.type === "1" && form.value.myAs2Id && form.value.partnerAs2Id
})

const handleDownload = async (command: string) => {
  const { myAs2Id, partnerAs2Id, partnerAlias } = form.value
  
  if (!myAs2Id || !partnerAs2Id) {
    ElMessage.error('Missing required certificate identifiers')
    return
  }

  const baseParams = { myAs2Id, partnerAs2Id }

  try {
    switch (command) {
      case 'p12-full':
        await downloadP12Certificate({ ...baseParams, downloadType: 'full' })
        break
      case 'p12-single':
        if (partnerAlias) {
          await downloadP12Certificate({ 
            ...baseParams, 
            downloadType: 'single',
            alias: partnerAlias
          })
        } else {
          ElMessage.warning('No partner certificate available')
        }
        break
      default:
        ElMessage.warning('Unknown download command')
    }
  } catch (error: any) {
    ElMessage.error(error.message || 'Download failed')
  }
}

const checkCertExists = async () => {
  try {
    const resp: any = await Api.cert.detail({
      myAs2Id: form.value.myAs2Id,
      partnerAs2Id: form.value.partnerAs2Id,
    })
    return !!resp?.data
  } catch {
    return false
  }
}

const save = async () => {
  if (!form.value.myAs2Id || !form.value.partnerAs2Id) {
    ElMessage.error("Please select my_as2_id and partner_as2_id")
    return false
  }

  /*if (!form.value.certificate) {
    ElMessage.error("Please upload the certificate")
    return false
  }*/
  const { uid, ...opt } = form.value

  try {
    if (route.query.type === "1") {
      await Api.cert.update(opt)
    } else {
      const exists = await checkCertExists()
      if (exists) {
        ElMessage.error("Certificate already exists for selected my_as2_id and partner_as2_id")
        return false
      }
      await Api.cert.create(opt)
    }

    ElMessage.success("Save Successful")
    router.back()
  } catch {
    // Error message is handled by axios interceptor
  }
}
</script>
<style lang="scss" scoped>
.header-buttons {
  display: flex;
  align-items: center;
  gap: 12px;
}

.white-box {
  background: var(--el-bg-color);
  border-radius: 24px;
  padding: 24px 32px;
  .line {
    border-bottom: 1px solid #d9d9d9;
    margin: 30px 0;
  }
  .upload-main {
    display: flex;
    flex-direction: column;
    align-items: center;
    .desc {
      font-size: 20px;
      font-weight: bold;
      padding-bottom: 10px;
    }
    .format-hint {
      margin-top: 12px;
      font-size: 13px;
      color: var(--el-text-color-secondary);
    }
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
  .your-cert-section {
    display: flex;
    flex-direction: column;
    gap: 12px;
    .cert-hint {
      display: flex;
      align-items: center;
      gap: 8px;
      .hint-text {
        color: var(--el-text-color-secondary);
        font-size: 13px;
      }
    }
  }
}
</style>
