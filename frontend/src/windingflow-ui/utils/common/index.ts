import { sha256 as Sha256 } from "js-sha256"
import { nanoid } from "nanoid"
import { Storage } from "../Storage"
import dayjs from "dayjs"
import utc from "dayjs/plugin/utc"
dayjs.extend(utc)
/**
 * @description     对象深拷贝
 *
 * @param       { source:Object }         source为需要拷贝的源对象
 * @return      { Object }                返回拷贝后的新的对象
 *
 * */
export function deepClone<T extends Array<T> | any>(sourceData: T): T {
  if (Array.isArray(sourceData)) {
    return sourceData.map((item) => deepClone(item)) as T
  }
  if (typeof sourceData !== "object" || sourceData === null || sourceData instanceof Function || sourceData instanceof Date || sourceData instanceof File || sourceData instanceof Symbol) {
    return sourceData
  }
  const obj: T = {} as T
  for (const key in sourceData) {
    if ((typeof sourceData[key] === "object" || sourceData[key] instanceof Date || sourceData[key] instanceof File) && sourceData[key] !== null) {
      obj[key] = deepClone(sourceData[key])
    } else {
      obj[key] = sourceData[key]
    }
  }
  return obj
}
export function getQueryString(key: string, path?: string) {
  const reg = new RegExp("(^|&)" + key + "=([^&]*)(&|$)", "i")
  const url = path || window.location.search.substr(1)
  const r = url.match(reg)
  if (r != null) {
    return decodeURI(r[2])
  }
  return ""
}
/**
 * 金额过滤器，千分位
 */
export function amount(num: number, digit = 2, sign = "$") {
  if (typeof num === "undefined") {
    return "--"
  }
  if (!num) {
    return (sign || "") + "0." + new Array(digit).fill("0").join("")
  }
  const numStr = parseFloat(num + "").toFixed(digit) //-0.0005返回仍然是-0.00
  const parts = numStr.toString().split(".")
  parts[0] = parts[0].replace(/\B(?=(\d{3})+(?!\d))/g, ",")
  if (numStr == "-0" || numStr == "-0.00") {
    parts[0] = "0"
  }
  if (num >= 0) {
    return (sign || "") + parts.join(".")
  } else {
    return "-" + (sign || "") + parts.join(".").replace("-", "")
  }
}

/**
 *
 * @param str 金额
 * @returns 四舍五入后的金额过滤器
 */

export const formatMoney = (num: number, digit = 2) => {
  // 四舍五入并保留两位小数
  const roundedAmount = Math.round(num * Math.pow(10, digit)) / Math.pow(10, digit)
  // 将数字转换为字符串，并添加千位分隔符
  let formattedAmount = roundedAmount.toFixed(digit).replace(/\d(?=(\d{3})+\.)/g, "$&,")
  // 去掉末尾的零
  formattedAmount = formattedAmount.replace(/\.?0+$/, "")
  return formattedAmount
}

export function sha256(str: string): ArrayBuffer {
  // const enc = new TextEncoder()
  // const digest3 = enc.encode(str)
  // const digest = sh.process(digest3).result?.buffer
  const a = Sha256.create()
  return a.update(str).arrayBuffer()
}
export function bufferToBase64(arrayBuffer: ArrayBuffer): string {
  return window
    .btoa(String.fromCharCode(...new Uint8Array(arrayBuffer)))
    .replace(/\+/g, "-")
    .replace(/\//g, "_")
    .replace(/=/g, "")
}
export function stringToArrayBuffer(str: string): ArrayBuffer {
  const array = new Uint8Array(str.length)
  for (let i = 0; i < str.length; i++) {
    array[i] = str.charCodeAt(i)
  }
  return array.buffer
}

export function tologin(appId = import.meta.env.VITE_CLIENT_ID, supplierId?: string, path = "/login/callback") {
  // 如果设置了自己的login url，则跳转过去
  if (import.meta.env.VITE_APP == "supplier") {
    // const appId = Storage.get("appId")
    location.href = "/login?supplierId=" + supplierId + "&appId=" + appId
    return
  }
  if (import.meta.env.VITE_APP === "edigateway") {
    location.href = "/login"
    return
  }
  sessionStorage.setItem("appId", appId)
  const redirectUri = location.origin + (path || "/login/callback")
  const clientId = appId
  const authServer = getAuthUrl()
  const codeVerifier = bufferToBase64(stringToArrayBuffer(nanoid(32)))
  const codeSha256 = sha256(codeVerifier)
  const codeChallenge = bufferToBase64(codeSha256)
  Storage.set("codeVerifier", codeVerifier)
  const queryParams = `response_type=code&client_id=${clientId}&scope=openid&code_challenge_method=S256&code_challenge=${codeChallenge}&redirect_uri=${redirectUri}`
  // return console.log(`${authServer}/oauth2/authorize?${queryParams}`)
  // 跳转之前，将当前路径存入缓存
  if (!location.pathname.includes("/login")) {
    sessionStorage.setItem("prevPath", location.pathname + location.search)
  }
  location.href = `${authServer}/oauth2/authorize?${queryParams}`
}
export function getAuthUrl(serverUrl = import.meta.env.VITE_SERVER_URL || location.origin, authServer = import.meta.env.VITE_AUTH_SERVER) {
  if (authServer) return authServer
  const sarray = serverUrl.split(".")
  const domainArray = ["auth", sarray[sarray.length - 3], sarray[sarray.length - 2], sarray[sarray.length - 1]]
  return serverUrl.split(":").shift() + "://" + domainArray.join(".")
}
export function getUsername(user: { username: string; nickname: string }) {
  if (!user.nickname && !user.username) return ""
  return user.nickname + (user.username ? "(" + user.username.replace(/@[a-zA-Z.\-_]+$/, "") + ")" : "")
}
export function formatDate(val: string | Date | number, fmt = "YYYY-MM-DD") {
  if (!val) return ""
  return dayjs(val).format(fmt)
}

export function isObjectValueEqual(a: any, b: any) {
  // 判断两个对象是否指向同一内存，指向同一内存返回 true
  if (a === b) return true // 获取两个对象键值数组
  const aProps = Object.getOwnPropertyNames(a)
  const bProps = Object.getOwnPropertyNames(b)
  // 判断两个对象键值数组长度是否一致，不一致返回 false
  if (aProps.length !== bProps.length) return false // 遍历对象的键值
  for (const prop in a) {
    // 判断 a 的键值，在 b 中是否存在，不存在，返回 false
    if (b.hasOwnProperty(prop)) {
      // 判断 a 的键值是否为对象，是则递归，不是对象直接判断键值是否相等，不相等返回 false
      if (typeof a[prop] === "object") {
        if (!isObjectValueEqual(a[prop], b[prop])) return false
      } else if (a[prop] !== b[prop]) {
        return false
      }
    } else {
      return false
    }
  }
  return true
}
// immediate 表示第一次是否立即执行
export function debounce(fn: () => void, wait = 1000, immediate = false) {
  let timer: any = null
  return function (...args: any[]) {
    if (timer) clearTimeout(timer)

    // ------ 新增部分 start ------
    // immediate 为 true 表示第一次触发后执行
    // timer 为空表示首次触发
    if (immediate && !timer) {
      fn.apply(this, args)
    }
    // ------ 新增部分 end ------

    timer = setTimeout(() => {
      fn.apply(this, args)
    }, wait)
  }
}

export function base64ToFile(base64: string, fileName: string) {
  // 将base64按照 , 进行分割 将前缀  与后续内容分隔开
  const data: any = base64.split(",")
  // 利用正则表达式 从前缀中获取图片的类型信息（image/png、image/jpeg、image/webp等）
  const type = data?.length && data[0].match(/:(.*?);/)[1]
  // 从图片的类型信息中 获取具体的文件格式后缀（png、jpeg、webp）
  const suffix = type.split("/")[1]
  // 使用atob()对base64数据进行解码  结果是一个文件数据流 以字符串的格式输出
  const bstr = window.atob(data[1])
  // 获取解码结果字符串的长度
  let n = bstr.length
  // 根据解码结果字符串的长度创建一个等长的整形数字数组
  // 但在创建时 所有元素初始值都为 0
  const u8arr = new Uint8Array(n)
  // 将整形数组的每个元素填充为解码结果字符串对应位置字符的UTF-16 编码单元
  while (n--) {
    // charCodeAt()：获取给定索引处字符对应的 UTF-16 代码单元
    u8arr[n] = bstr.charCodeAt(n)
  }
  // 利用构造函数创建File文件对象
  // new File(bits, name, options)
  const file = new File([u8arr], `${fileName}.${suffix}`, {
    type: type as string,
  })
  // 将File文件对象返回给方法的调用者
  return file
}

export function generateUUID() {
  let dt = new Date().getTime()
  const uuid = "xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx".replace(/[xy]/g, function (c) {
    const r = (dt + Math.random() * 16) % 16 | 0
    dt = Math.floor(dt / 16)
    return (c === "x" ? r : (r & 0x3) | 0x8).toString(16)
  })
  return uuid
}
