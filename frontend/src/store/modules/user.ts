import { Module } from "vuex"
import { GlobalDataProps } from "../index"
import { Storage } from "windingflow-ui/utils/Storage"
import { getQueryString } from "windingflow-ui/utils/common"
export interface UserType {
  [key: string]: any
  id?: string
  name?: string
  username?: string
  nickname?: string
  email?: false
  phone?: string
}

export interface UserProps {
  user: UserType
  token: string
  appId: string
}
const initToken = Storage.get("token") || {}
const initUser = Storage.get("userInfo") || {}
const initAppId = getQueryString("appId") || sessionStorage.getItem("appId") || (import.meta.env.DEV ? import.meta.env.VITE_CLIENT_ID : "")
function getUserFromToken(token: string) {
  let userInfo = {}
  try {
    if (token) {
      const jwtClaimsJson = decodeURIComponent(decodeURIComponent(escape(atob(token.split(".")[1]))))
      const jwtClaims = JSON.parse(jwtClaimsJson)
      userInfo = { id: jwtClaims.userId, username: jwtClaims.sub, ...jwtClaims }
    }
  } catch (e) {}
  return userInfo
}

const userModule: Module<UserProps, GlobalDataProps> = {
  namespaced: true,
  state: {
    user: initUser,
    token: initToken,
    appId: initAppId,
  },
  mutations: {
    setUser: (state, preload: UserType) => {
      state.user = preload
      Storage.set("userInfo", preload)
    },
    setToken: (state, preload: string) => {
      state.token = preload
      Storage.set("token", preload)
    },
  },
  actions: {},
}
export default userModule
