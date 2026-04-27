<template>
  <div class="container-footer">
    <div class="language-text">
      Language / 语言:
      <el-button link @click="changeLang">{{ locale }}</el-button>
    </div>
  </div>
</template>
<script setup lang="ts">
import { Storage } from "windingflow-ui/utils/Storage"
import { useI18n } from "vue-i18n"
const { locale } = useI18n()
const changeLang = () => {
  const newLang = locale.value === "en" ? "zh" : "en"
  Storage.set("lang", newLang)
  window.location.reload()
}
</script>

<style lang="scss" scoped>
.container-footer {
  height: 32px;
  background-color: rgb(229 231 235 / 50%);
  .language-text {
    line-height: 32px;
    padding: 0 20px;
    font-weight: 600;
    opacity: 0.7;
    display: flex;
    align-items: center;
    .el-button {
      margin-left: 5px;
      color: #000;
      text-transform: uppercase;
      font-weight: 600;
    }
  }
}
</style>
