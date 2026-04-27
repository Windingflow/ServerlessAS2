import { defineConfig, loadEnv } from "vite"
import vue from "@vitejs/plugin-vue"
import AutoImport from "unplugin-auto-import/vite"
import Components from "unplugin-vue-components/vite"
import { resolve } from "path"
// https://vitejs.dev/config/
export default ({ mode }) =>
  defineConfig({
    plugins: [
      vue(),
      AutoImport({
        imports: ["vue", "vue/macros", "vue-router", "vuex"],
        dts: "src/types/auto-imports.d.ts",
      }),
      Components({
        dts: "src/types/components.d.ts",
      }),
    ],
    resolve: {
      alias: {
        "@": resolve(__dirname, "src"),
        "~": resolve(__dirname, "src/windingflow-ui"),
        "windingflow-ui": resolve(__dirname, "src/windingflow-ui"),
      },
      extensions: [".ts", ".js", ".vue", ".json", ".mjs"],
    },
    css: {
      preprocessorOptions: {
        scss: {
          api: 'modern',
          additionalData: '@use "@/windingflow-ui/theme-chalk/src/style/vars.scss" as *;@use "@/windingflow-ui/theme-chalk/src/style/mixins.scss" as *;', // 添加公共样式
        },
      },
    },
    server: {
      port: 8040, // 端口
      open: false, // 启动打开浏览器
      host: "127.0.0.1",
      proxy: {
        "/Prod": {
          target: "https://vlv6lj2opi.execute-api.us-west-1.amazonaws.com",
          changeOrigin: true,
        },
      },
    },
  })
