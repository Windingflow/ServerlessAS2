module.exports = {
  root: true,
  env: {
    browser: true,
    es2021: true,
    node: true,
  },
  /* 指定如何解析语法。可以为空，但若不为空，只能配该值。*/
  parser: "vue-eslint-parser",
  parserOptions: {
    parser: "@typescript-eslint/parser",
    ecmaVersion: "12",
    sourceType: "module",
  },
  extends: ["plugin:vue/vue3-recommended", "plugin:@typescript-eslint/recommended", "prettier", "plugin:prettier/recommended"], //相当于，用 prettier 的规则，覆盖掉 eslint:recommended 的部分规则。Version 8.0.0 (2021-02-21)Changed: All configs have been merged into one!
  plugins: ["prettier", "@typescript-eslint"], //eslint-plugin-prettier 将 prettier 的能力集成到 eslint 中。按照 prettier 的规则检查代码规范性，并进行修复。
  rules: {
    "no-console": process.env.NODE_ENV === "production" ? "warn" : "off",
    "no-debugger": process.env.NODE_ENV === "production" ? "warn" : "off",
    "@typescript-eslint/no-explicit-any": "off",
    "vue/no-v-html": "off",
  },
}
