<template>
  <div class="auth-container">
    <div class="auth-card">
      <div class="auth-header">
        <img src="@/assets/serverlessas2-logo.svg" alt="ServerlessAS2" class="auth-logo" />
        <h2 class="auth-title">Reset your password</h2>
      </div>
      <el-form ref="formRef" :model="form" :rules="rules" :label-position="'top'" @submit.prevent="submit">
        <el-form-item v-if="!sendSuccess" :label="$t('common.username')" prop="username">
          <el-input v-model="form.username" :disabled="loading" size="large"></el-input>
        </el-form-item>
        <template v-else>
          <el-form-item :label="$t('common.verificationCode')" prop="confirmationCode">
            <el-input v-model="form.confirmationCode" :disabled="loading" size="large"></el-input>
          </el-form-item>
          <el-form-item :label="$t('common.password')" prop="password">
            <el-input v-model="form.password" type="password" :disabled="loading" size="large" show-password></el-input>
          </el-form-item>
          <el-form-item :label="$t('common.repeatPassword')" prop="password1">
            <el-input v-model="form.password1" type="password" :disabled="loading" size="large" show-password></el-input>
          </el-form-item>
        </template>
        <el-form-item class="auth-action">
          <el-button class="auth-btn" type="primary" :loading="loading" native-type="submit">
            {{ sendSuccess ? 'Reset Password' : 'Send Code' }}
          </el-button>
        </el-form-item>
      </el-form>
      <div class="auth-footer">
        <span>Remember your password?</span>
        <el-button type="primary" link @click="signIn">Sign In</el-button>
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { CognitoIdentityProviderClient, ForgotPasswordCommand, ConfirmForgotPasswordCommand } from "@aws-sdk/client-cognito-identity-provider"
import { Ref } from "vue"
import { ElForm, ElMessage } from "element-plus"
import i18n from "@/locales"

const { t } = i18n.global
const router = useRouter()

const form = ref({
  username: "",
  password: "",
  password1: "",
  confirmationCode: "",
})

const rules = {
  username: [{ required: true, message: t("common.rule.notEmpty", { name: t("common.username") }), trigger: "blur" }],
  password: [{ required: true, message: t("common.rule.notEmpty", { name: t("common.password") }), trigger: "blur" }],
  password1: [{ required: true, message: t("common.rule.notEmpty", { name: t("common.repeatPassword") }), trigger: "blur" }],
  confirmationCode: [{ required: true, message: t("common.rule.notEmpty", { name: t("common.verificationCode") }), trigger: "blur" }],
}

const formRef: Ref<InstanceType<typeof ElForm> | undefined> = ref()
const loading = ref(false)
const sendSuccess = ref(false)

const submit = () => {
  formRef.value?.validate(async (valid) => {
    if (!valid) return
    if (sendSuccess.value && form.value.password !== form.value.password1) {
      ElMessage.error(t("common.passwordValid"))
      return false
    }
    const client = new CognitoIdentityProviderClient({ region: import.meta.env.VITE_REGION || "us-west-1" })
    if (!sendSuccess.value) {
      loading.value = true
      const command = new ForgotPasswordCommand({
        ClientId: import.meta.env.VITE_CLIENT_ID,
        Username: form.value.username,
      })
      client
        .send(command)
        .then(() => {
          sendSuccess.value = true
          ElMessage.success("Verification code sent to your email")
        })
        .catch((err) => {
          ElMessage.error(err.message)
        })
        .finally(() => (loading.value = false))
    } else {
      loading.value = true
      const command = new ConfirmForgotPasswordCommand({
        ClientId: import.meta.env.VITE_CLIENT_ID,
        Username: form.value.username,
        Password: form.value.password,
        ConfirmationCode: form.value.confirmationCode,
      })
      client
        .send(command)
        .then(() => {
          ElMessage.success(t("common.resetSuccessful"))
          router.push("/login")
        })
        .catch((err) => {
          ElMessage.error(err.message)
        })
        .finally(() => (loading.value = false))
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
