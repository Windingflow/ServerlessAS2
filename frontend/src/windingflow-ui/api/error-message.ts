import { AxiosResponse, AxiosRequestConfig } from "axios"
import { MessageBox } from "windingflow-ui"
import i18n from "~/utils/locales"
const { t } = i18n.global
let configList: AxiosRequestConfig[] = []
let timer: NodeJS.Timeout | null = null
export function showPermissionMsg(response: AxiosResponse) {
  //先将数据存入数组
  configList.push(response.config)
  timer && window.clearTimeout(timer)
  timer = setTimeout(() => {
    const msgStr = configList.map((config) => `<div>【${config.method?.toUpperCase()}】${config.url}</div>`)
    MessageBox.confirm({
      title: t("common.tips.title"),
      message: `<div style="text-align:center;font-size:20px;padding-bottom:50px;">
        <div>${t("common.tips.noPermissions")}</div>
        ${msgStr}
          </div>`,
      confirmBtnText: "Confirm Cancel",
      cancelBtnText: "No, keep this order",
      hiddenFooter: true,
      onCancel: () => {
        configList = []
      },
    })
    configList = []
  })
}
