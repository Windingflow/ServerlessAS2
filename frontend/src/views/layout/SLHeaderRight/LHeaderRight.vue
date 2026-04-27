<template>
  <el-dropdown trigger="click" class="menu-item item-avatar" @command="handleCommand">
    <span class="toggle">
      <i class="iconfont icon-user"></i><span class="name">{{ getUsername(user) }}</span> <el-icon style="margin-left: 5px"><arrow-down /></el-icon
    ></span>
    <template #dropdown>
      <el-dropdown-menu>
        <!-- <el-dropdown-item command="a">User Center</el-dropdown-item> -->
        <el-dropdown-item command="b">{{ t("common.loginOut") }}</el-dropdown-item>
      </el-dropdown-menu>
    </template>
  </el-dropdown>
</template>
<script setup lang="ts">
import { ArrowDown } from "@element-plus/icons-vue"
import { Storage } from "windingflow-ui/utils/Storage"
import { getUsername, getAuthUrl } from "windingflow-ui/utils/common"
import i18n from "@/locales"
const { t } = i18n.global
const store = useStore()
const router = useRouter()
const user = computed(() => store.state.user.user)

const handleCommand = (command: string) => {
  switch (command) {
    case "a":
      break
    case "b":
      Storage.remove("token")
      console.log("xxx")
      router.push("/login")
      break
  }
}
</script>
<style scoped lang="scss">
.menu-item {
  display: inline-block;
  vertical-align: top;
  padding-left: 10px;
  padding-right: 10px;
  margin: 0;
  height: 100%;
  color: inherit;
  border-radius: 0;
  cursor: pointer;
  color: var(--header-text-color);
  &:hover {
    background: rgba(200, 200, 200, 0.1);
  }
  :deep(.el-icon) {
    font-size: 14px;
  }
  > i {
    vertical-align: top;
  }
}

.item-avatar {
  display: inline-flex;
  align-items: center;
  .avatar {
    vertical-align: middle;
  }
  .toggle {
    cursor: pointer;
    padding: 10px 0;
    display: flex;
    white-space: nowrap;
    align-items: center;
    span {
      vertical-align: middle;
    }
    .name {
      margin-left: 10px;
    }
    .el-icon {
      vertical-align: middle;
    }
  }
}
</style>
