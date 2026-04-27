import { Module } from "vuex"
import { GlobalDataProps } from "@/store/index"

export interface AppProps {
  aliveIncludes: string[]
}

const layoutModule: Module<AppProps, GlobalDataProps> = {
  namespaced: true,
  state: {
    aliveIncludes: ["PurchaseOrderList", "PurchaseShipmentList", "PurchaseInvoiceList", "PurchasePaymentList", "PurchaseProductList", "PurchasePartnerList", "PurchaseSerialNumberList"],
  } as AppProps,
  mutations: {
    addAliveExclude(state, preload) {
      if (!state.aliveIncludes.includes(preload)) {
        state.aliveIncludes.push(preload)
      }
    },
    clearAliveExclude(state) {
      state.aliveIncludes = []
    },
  },
  actions: {},
}

export default layoutModule
