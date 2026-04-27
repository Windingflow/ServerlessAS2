/*
 * purchase
 */
import { RouteRecordRaw } from "vue-router"
import i18n from "@/locales"
const { t } = i18n.global
const routes: Array<RouteRecordRaw> = [
  {
    path: "edigateway/as2Instance",
    meta: { title: "AS2 Intances" },
    name: "edigateway",
    component: () => import("@/views/layout/EmptyLayout.vue"),
    children: [
      {
        path: "",
        meta: { title: "AS2 Instances" },
        component: () => import("@/views/edigateway/as2/IndexView.vue"),
      },
      {
        path: "create",
        meta: { title: "AS2 Instances Create" },
        component: () => import("@/views/edigateway/as2/create/IndexView.vue"),
      },
      {
        path: "detail",
        meta: { title: "AS2 Instances Detail" },
        component: () => import("@/views/edigateway/as2/detail/IndexView.vue"),
      },
    ],
  },
  {
    path: "edigateway/partner",
    meta: { title: "Partner" },
    name: "partner",
    component: () => import("@/views/layout/EmptyLayout.vue"),
    children: [
      {
        path: "",
        meta: { title: "Partner List" },
        component: () => import("@/views/edigateway/partner/IndexView.vue"),
      },
      {
        path: "create",
        meta: { title: "Partner Create" },
        component: () => import("@/views/edigateway/partner/create/IndexView.vue"),
      },
      {
        path: "detail",
        meta: { title: "Partner Detail" },
        component: () => import("@/views/edigateway/partner/detail/IndexView.vue"),
      },
    ],
  },
  {
    path: "edigateway/partnership",
    meta: { title: "PartnerShip" },
    name: "partnership",
    component: () => import("@/views/layout/EmptyLayout.vue"),
    children: [
      {
        path: "",
        meta: { title: "PartnerShip List" },
        component: () => import("@/views/edigateway/partnership/IndexView.vue"),
      },
      {
        path: "create",
        meta: { title: "PartnerShip Create" },
        component: () => import("@/views/edigateway/partnership/create/IndexView.vue"),
      },
      {
        path: "detail",
        meta: { title: "Partner Detail" },
        component: () => import("@/views/edigateway/partnership/create/IndexView.vue"),
      },
    ],
  },
  {
    path: "edigateway/cert",
    meta: { title: "Certificate" },
    name: "cert",
    component: () => import("@/views/layout/EmptyLayout.vue"),
    children: [
      {
        path: "",
        meta: { title: "Cert List" },
        component: () => import("@/views/edigateway/cert/IndexView.vue"),
      },
      {
        path: "create",
        meta: { title: "Cert Create" },
        component: () => import("@/views/edigateway/cert/create/IndexView.vue"),
      },
      {
        path: "detail",
        meta: { title: "Cert Detail" },
        component: () => import("@/views/edigateway/cert/create/IndexView.vue"),
      },
    ],
  },
  {
    path: "edigateway/trackLog",
    meta: { title: "TrackLog" },
    name: "trackLog",
    component: () => import("@/views/layout/EmptyLayout.vue"),
    children: [
      {
        path: "",
        meta: { title: "Cert List" },
        component: () => import("@/views/edigateway/trackLog/IndexView.vue"),
      },
    ],
  },
  {
    path: "edigateway/send",
    meta: { title: "Send File" },
    name: "sendFile",
    component: () => import("@/views/edigateway/send/IndexView.vue"),
  },
]
export default routes
