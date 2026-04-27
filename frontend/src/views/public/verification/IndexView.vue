<template>
  <div class="auth-container">
    <div class="auth-card">
      <div class="auth-header">
        <img src="@/assets/serverlessas2-logo.svg" alt="ServerlessAS2" class="auth-logo" />
        <h2 class="auth-title">Verify your account</h2>
        <p class="auth-subtitle">We've sent a verification code to your email</p>
      </div>
      <el-form ref="formRef" :model="form" :rules="rules" :label-position="'top'" @submit.prevent="submit">
        <el-form-item :label="$t('common.yourUserName')">
          <div class="username-display">{{ username }}</div>
        </el-form-item>
        <el-form-item :label="$t('common.verificationCode')" prop="code">
          <el-input v-model="form.code" :disabled="loading" size="large" placeholder="Enter 6-digit code"></el-input>
        </el-form-item>
        <el-form-item class="auth-action">
          <el-button class="auth-btn" type="primary" :loading="loading" native-type="submit">Verify Account</el-button>
        </el-form-item>
      </el-form>
      <div class="auth-footer">
        <span>Already verified?</span>
        <el-button type="primary" link @click="signIn">Sign In</el-button>
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { CognitoIdentityProviderClient, ConfirmSignUpCommand } from "@aws-sdk/client-cognito-identity-provider"
import { Ref } from "vue"
import { ElForm, ElMessage } from "element-plus"
import i18n from "@/locales"

const { t } = i18n.global
const route = useRoute()
const router = useRouter()

const username = computed(() => route.query.username)

const form = ref({
  code: "",
})

const rules = {
  code: [{ required: true, message: t("common.rule.notEmpty", { name: t("common.verificationCode") }), trigger: "blur" }],
}

const formRef: Ref<InstanceType<typeof ElForm> | undefined> = ref()
const loading = ref(false)

const submit = () => {
  formRef.value?.validate(async (valid) => {
    if (!valid) return
    const client = new CognitoIdentityProviderClient({ region: import.meta.env.VITE_REGION || "us-west-1" })
    const confirmCommand = new ConfirmSignUpCommand({
      ClientId: import.meta.env.VITE_CLIENT_ID,
      Username: route.query.username as string,
      ConfirmationCode: form.value.code,
    })
    try {
      loading.value = true
      await client.send(confirmCommand)
      ElMessage.success(t("common.registrySuccessfulTips"))
      router.push("/login")
    } catch (e: any) {
      ElMessage.error(e.message)
    } finally {
      loading.value = false
    }
  })
}

const signIn = () => {
  router.push("/login")
}
</script>

<style lang="scss" scoped>
.auth-container {
  width: 100vw;
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
}

.auth-card {
  background: #fff;
  padding: 48px;
  width: 100%;
  max-width: 420px;
  border-radius: 12px;
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.08);
}

.auth-header {
  text-align: center;
  margin-bottom: 40px;
}

.auth-logo {
  height: 100px;
  width: auto;
}

.auth-title {
  margin-top: 24px;
  font-size: 20px;
  font-weight: 600;
  color: #1a1a1a;
}

.auth-subtitle {
  margin-top: 8px;
  font-size: 14px;
  color: #606266;
}

.username-display {
  font-weight: 500;
  color: #0066cc;
  padding: 8px 0;
}

:deep(.el-form) {
  .el-form-item {
    margin-bottom: 20px;
  }

  .el-form-item__label {
    font-weight: 500;
    color: #1a1a1a;
    padding-bottom: 8px;

    &::before {
      display: none !important;
    }
  }

  .el-input__wrapper {
    border-radius: 6px;
  }
}

.auth-action {
  margin-top: 32px;
  margin-bottom: 0;
}

.auth-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 6px;
  background: #0066cc;
  border-color: #0066cc;

  &:hover {
    background: #0055aa;
    border-color: #0055aa;
  }
}

.auth-footer {
  text-align: center;
  margin-top: 24px;
  color: #606266;
  font-size: 14px;

  .el-button {
    font-size: 14px;
    padding: 0;
    margin-left: 4px;
  }
}
</style>
