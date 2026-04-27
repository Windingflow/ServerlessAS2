import { getInstance } from "element-plus/es/components/message/src/instance"
export function initMessage() {
  const _onclick = (e) => {
    if (e.target?.className?.includes && typeof e.target.className == "string" && e.target.className.includes("el-message")) {
      const id = e.target.id
      const ins = getInstance(id)
      ins.current.vm.props?.onClose && ins.current.vm.props.onClose()
    }
  }
  document.addEventListener("click", _onclick, true)
}
