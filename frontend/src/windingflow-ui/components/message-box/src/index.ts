// create-api.ts
import { createVNode, render, nextTick, App, VNode } from "vue"
import FormModal from "./MessageBox.vue"
import { MessageBoxOptions } from "./types"
let _app: App<Element>
interface MessageBoxInstance {
  confirm: (options: MessageBoxOptions) => Promise<void>
  install: (app: App<Element>) => void
}

const confirm: (options: MessageBoxOptions) => Promise<void> = (options: MessageBoxOptions) => {
  return new Promise((resolve, reject) => {
    // 组件实例
    let formModal: VNode | null
    const container = document.createElement("div")
    // 移除组件
    const remove = () => {
      formModal = null
      render(null, container)
      container.remove()
      reject()
    }
    const confirmFun = options.confirm
      ? null
      : async () => {
          resolve()
        }
    formModal = createVNode(FormModal, { confirm: confirmFun, ...options, remove })
    // 使当前模态框继承App实例上下文
    nextTick(() => {
      _app && formModal && (formModal.appContext = _app._instance?.appContext || _app._context || null)
      render(formModal, container)
      document.body.appendChild(container)
    })
  })
}
// 暴露一个插件 API
const install = (app: App<Element>) => {
  _app = app
  app.config.globalProperties["$messageBox"] = MessageBox
}
/**
 * 创建表单模态框
 */
const MessageBox: MessageBoxInstance = {
  confirm,
  install,
}
export { MessageBox }
export default MessageBox
