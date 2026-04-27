<template>
  <el-dropdown trigger="click" class="menu-item item-avatar" @command="handleCommand">
    <span class="toggle">
      <i class="iconfont icon-user"></i><span class="name">{{ user.name || user.username }}</span> <el-icon><arrow-down /></el-icon
    ></span>
    <template #dropdown>
      <el-dropdown-menu>
        <!-- <el-dropdown-item command="a">User Center</el-dropdown-item> -->
        <el-dropdown-item command="b">Logout</el-dropdown-item>
      </el-dropdown-menu>
    </template>
  </el-dropdown>
</template>
<script setup lang="ts">
import { ArrowDown } from "@element-plus/icons-vue"
import { getAuthUrl } from "~/utils/common"
const router = useRouter()
const store = useStore()
const user = computed(() => store.state.user.user)

const handleCommand = (command: string) => {
  switch (command) {
    case "a":
      break
    case "b":
      store.dispatch("user/logout").finally(() => {
        location.href = getAuthUrl() + "/logout"
      })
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
    color: var(--el-color-white);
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
