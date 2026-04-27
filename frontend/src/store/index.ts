import { createStore } from "vuex"
import user, { UserProps } from "./modules/user"
import app, { AppProps } from "./modules/app"
export interface GlobalDataProps {
  user: UserProps
  app: AppProps
}

export default createStore<GlobalDataProps>({
  mutations: {},
  actions: {},
  modules: {
    user,
    app,
  },
})
