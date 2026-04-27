import { createI18n } from "vue-i18n"
import { Storage } from "windingflow-ui/utils/Storage"

import en from "./en"
import zh from "./zh-cn"

const messages = {
  en,
  zh,
}

// const language = (navigator.language || "en").toLocaleLowerCase()

const i18n = createI18n({
  locale: Storage.get("lang") || "en",
  fallbackLocale: "en",
  messages,
  legacy: false,
})

export default i18n
