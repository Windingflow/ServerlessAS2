import BaseIcon from "./src/BaseIcon.vue"

import { createVNode } from "vue"
const create = (name: string) => createVNode(BaseIcon, { name })
// const iconMap = ["save", "upload", "user", "home", "arrow-left"]
// const icons = iconMap.map((a) => {
//   const name = "icon-" + a
//   const key = name.replace(/^[a-z]|-[a-z]/g, ($1) => $1.toLocaleUpperCase().replace(/-/g, ""))
//   const o: WIconItem = {}
//   o[key] = create(name)
//   return o
// })
// export default icons
export * from "./src"
export const IconUpload = create("icon-upload")
