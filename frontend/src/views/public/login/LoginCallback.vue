<template>
  <div class="container">
    <div class="wapper">
      <template v-if="loading">
        <div class="loading"><img src="/static/images/loading.svg" /></div>
        <div class="tip-title">Loading...</div>
      </template>
      <div v-else-if="errMsg" class="is-error">
        <div class="tip-img"><span>!</span></div>
        <div class="tip-title">{{ errMsg }}</div>
        <div class="controls">
          <el-button v-if="hasBack" type="default" round @click="back">Back{{ hasBack }}</el-button>
          <el-button type="primary" round @click="retry">Retry</el-button>
        </div>
      </div>
      <div v-else class="is-success">
        <div class="tip-img"><span>√</span></div>
        <div class="tip-title">Login successfull. Waiting to jump...</div>
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import router from "@/router"
import { Storage } from "windingflow-ui/utils/Storage"
import axios from "axios"
import { tologin, getAuthUrl } from "windingflow-ui/utils/common"
import Cookies from "js-cookie"
const store = useStore()
const prevPath = sessionStorage.getItem("prevPath")
let appId = sessionStorage.getItem("appId")
if (!appId && prevPath) {
  appId = getQueryString("appId", prevPath.split("?").pop())
}
store.commit("user/setAppId", appId)
const loading = ref(false)
const errMsg = ref("")
const getData = () => {
  const clientId = appId || import.meta.env.VITE_CLIENT_ID
  if (!clientId) {
    errMsg.value = "appId needed"
    return
  }
  const authServer = getAuthUrl()
  if (!authServer) {
    errMsg.value = "authServer url needed"
    return
  }
  let codeVerifier = Storage.get("codeVerifier")
  if (!codeVerifier) {
    errMsg.value = "codeVerifier needed"
    return
  }

  let redirectUri = location.origin + "/login/callback"
  const uid = Cookies.get("uid")
  const redirectUrl = location.href
  if (redirectUrl.indexOf("code=") > -1) {
    let code = redirectUrl.split("code=")[1]
    let queryParams = `client_id=${clientId}&grant_type=authorization_code&code=${code}&redirect_uri=${redirectUri}&code_verifier=${codeVerifier}`
    loading.value = true
    axios({
      url: `${authServer}/oauth2/token?${queryParams}`,
      method: "post",
      headers: {
        "Content-Type": "application/x-www-form-urlencoded",
      },
    })
      .then((response) => {
        const token = response.data.access_token
        if (import.meta.env.PROD) {
          if (!uid) {
            errMsg.value = "The cookie uid is lost"
            return
          }
        }
        if (token) {
          const jwtClaimsJson = decodeURIComponent(decodeURIComponent(escape(atob(token.split(".")[1]))))
          // console.log(jwtClaimsJson, "jwtClaimsJson")
          // console.log("jwtClaimsJson", jwtClaimsJson)
          store.commit("user/setToken", token)
          let jwtClaims = JSON.parse(jwtClaimsJson)
          if (jwtClaims) {
            // console.log("jwtClaims", jwtClaims)
            // store.commit("user/setUser", { id: jwtClaims.userId, username: jwtClaims.sub, ...jwtClaims })
          }
          router.push({ path: prevPath || "/", query: { appId: appId } })
          prevPath && sessionStorage.removeItem("prevPath")
        } else {
          errMsg.value = "Can not get the access_token"
        }
      })
      .catch((e) => {
        errMsg.value = e.response?.data?.error || "Request Failed!"
      })
      .finally(() => {
        loading.value = false
      })
  } else {
    errMsg.value = "Code is missing"
  }
}
onMounted(() => {
  getData()
})
const hasBack = computed(() => window.history.length)
const back = () => {
  history.back()
}
const retry = () => {
  tologin(store.state.user.appId)
}
</script>
<style lang="scss" scoped>
.container {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 50px 0;
  height: 100vh;
}
.wapper {
  background-color: #fff;
  padding: 50px;
  min-width: 500px;
  text-align: center;
  margin-top: -80px;
  .tip-img {
    width: 1em;
    height: 1em;
    display: inline-block;
    border-radius: 50%;
    background-color: #eee;
    font-size: 80px;
    display: inline-flex;
    justify-content: center;
    align-items: center;
    span {
      font-size: 40px;
      vertical-align: top;
      font-weight: bold;
    }
  }
  .tip-title {
    margin-top: 30px;
    font-size: 18px;
  }
  .controls {
    margin-top: 30px;
    .el-button {
      min-width: 120px;
    }
  }
  .is-error {
    color: #e96767;
    .tip-img {
      background-color: #e96767;
      color: #fff;
    }
  }
  .is-success {
    color: #56cc69;
    .tip-img {
      background-color: #56cc69;
      color: #fff;
    }
  }
}
</style>
