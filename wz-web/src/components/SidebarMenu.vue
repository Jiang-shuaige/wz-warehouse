<template>
  <el-menu
    :collapse="collapsed"
    :default-active="activeMenu"
    :collapse-transition="false"
    background-color="transparent"
    text-color="rgba(255, 255, 255, 0.66)"
    active-text-color="#ffffff"
    router
    class="sidebar-menu"
  >
    <div v-if="!collapsed" class="menu-section-label">导航菜单</div>

    <el-menu-item v-for="item in menuItems" :key="item.path" :index="item.path">
      <el-icon>
        <component :is="item.icon" />
      </el-icon>
      <template #title>
        <span>{{ item.title }}</span>
      </template>
    </el-menu-item>
  </el-menu>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'

defineProps({
  collapsed: {
    type: Boolean,
    default: false
  }
})

const route = useRoute()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)

const menuItems = computed(() => {
  const items = [
    { path: '/dashboard', title: '工作台', icon: 'Odometer' },
    { path: '/material', title: '物资管理', icon: 'Box' },
    { path: '/inbound', title: '入库管理', icon: 'Download' },
    { path: '/outbound', title: '出库管理', icon: 'Upload' },
    { path: '/reports', title: '统计报表', icon: 'DataAnalysis' }
  ]

  // 用户管理仅 admin 角色可见
  if (userStore.isAdmin) {
    items.push({ path: '/user', title: '用户管理', icon: 'User' })
  }

  return items
})
</script>

<style scoped>
.sidebar-menu {
  border-right: none;
  background: transparent;
  padding: 10px 12px;
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
}

.menu-section-label {
  padding: 10px 12px 8px;
  font-size: 10.5px;
  letter-spacing: 1.6px;
  color: rgba(255, 255, 255, 0.32);
  text-transform: uppercase;
}

.sidebar-menu :deep(.el-menu-item) {
  height: 44px;
  line-height: 44px;
  margin-bottom: 4px;
  border-radius: 10px;
  font-size: 14px;
  transition: background 0.2s ease, color 0.2s ease;
}

.sidebar-menu :deep(.el-menu-item .el-icon) {
  font-size: 18px;
  margin-right: 10px;
}

.sidebar-menu :deep(.el-menu-item:hover) {
  background: rgba(255, 255, 255, 0.07) !important;
  color: #fff !important;
}

.sidebar-menu :deep(.el-menu-item.is-active) {
  background: linear-gradient(100deg, rgba(59, 130, 246, 0.95), rgba(37, 99, 184, 0.75)) !important;
  color: #fff !important;
  font-weight: 600;
  box-shadow: 0 8px 18px rgba(37, 99, 184, 0.32);
}

.sidebar-menu :deep(.el-menu-item.is-active .el-icon) {
  color: #fff;
}

.sidebar-menu.el-menu--collapse {
  padding: 10px 8px;
}

.sidebar-menu.el-menu--collapse :deep(.el-menu-item) {
  justify-content: center;
  padding: 0 !important;
}

.sidebar-menu.el-menu--collapse :deep(.el-menu-item .el-icon) {
  margin-right: 0;
}
</style>
