import axios from "axios"
import { ElNotification, dayjs } from "element-plus"

let version: any = null
let errorTime = 0 // 错误重试次数，重试10次停止
const maxRetryCount = 10 // 最大重试次数
const duration = 5 * 60 * 1000 // 检测频率
let timer // 定时器
export function checkVersion() {
  if (import.meta.env.DEV) return
  timer && window.clearTimeout(timer)
  let base = import.meta.env.VITE_BASE || ""
  if (base && !/\//.test(base)) {
    base = "/" + base
  }
  axios
    .get(base + "/version.json", { params: { r: Math.random() } })
    .then((res) => {
      // 成功则清空重试次数
      errorTime = 0
      if (!version) {
        version = res.data
      } else {
        // 判断当前版本
        if (version.commitId != res.data.commitId) {
          ElNotification({
            title: "New version updates",
            type: "warning",
            duration: 0,
            offset: 50,
            message: `<div style="display:flex;flex-direction: column;align-items: flex-start;width: 100%;margin-top: 10px;"><div style="margin-bottom: 10px;">Update Time：${dayjs(res.data.timestemp).format(
              "YYYY-MM-DD HH:mm:ss"
            )}</div><div style="margin-right: 10px;" class="el-button el-button--primary is-round" onclick="location.reload()">Refresh now</div></div>`,
            dangerouslyUseHTMLString: true,
          })
          return
        }
      }
      timer = setTimeout(() => {
        checkVersion()
      }, duration)
    })
    .catch(() => {
      errorTime++
      if (errorTime >= maxRetryCount) return
      timer = setTimeout(() => {
        checkVersion()
      }, 20000)
    })
}
