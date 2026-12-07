<template>
  <el-container class="main-container">
    <el-aside :width="isCollapsed ? '68px' : '224px'" class="main-aside">
      <div class="logo-wrapper">
        <div class="logo-mark">
          <el-icon :size="20"><Box /></el-icon>
        </div>
        <span v-show="!isCollapsed" class="logo-text">物资库存管理</span>
      </div>

      <SidebarMenu :collapsed="isCollapsed" />

      <div v-show="!isCollapsed" class="aside-footer">
        <span class="aside-footer-dot"></span>
        <span>系统运行正常</span>
        <em>v1.0</em>
      </div>
    </el-aside>

    <el-container class="main-content">
      <el-header class="main-header">
        <NavHeader :collapsed="isCollapsed" @toggle-sidebar="toggleSidebar" />
      </el-header>
      <el-main class="main-body">
        <router-view v-slot="{ Component }">
          <transition name="page-fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref } from 'vue'
import SidebarMenu from '@/components/SidebarMenu.vue'
import NavHeader from '@/components/NavHeader.vue'

const isCollapsed = ref(false)

function toggleSidebar() {
  isCollapsed.value = !isCollapsed.value
}
</script>

<style scoped>
.main-container {
  width: 100%;
  height: 100vh;
}

.main-aside {
  position: relative;
  display: flex;
  flex-direction: column;
  background:
    radial-gradient(120% 60% at 100% 0%, rgba(96, 165, 250, 0.16) 0%, rgba(96, 165, 250, 0) 55%),
    linear-gradient(180deg, #14294a 0%, #173555 58%, #122444 100%);
  transition: width 0.28s cubic-bezier(0.4, 0, 0.2, 1);
  overflow: hidden;
}

.logo-wrapper {
  height: 64px;
  display: flex;
  align-items: center;
  gap: 11px;
  padding: 0 18px;
  flex-shrink: 0;
  border-bottom: 1px solid rgba(255, 255, 255, 0.07);
}

.logo-mark {
  width: 34px;
  height: 34px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #3b82f6, #2563b8);
  color: #fff;
  flex-shrink: 0;
  box-shadow: 0 6px 16px rgba(37, 99, 184, 0.4);
}

.logo-text {
  color: #fff;
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 0.5px;
  white-space: nowrap;
}

.aside-footer {
  margin-top: auto;
  display: flex;
  align-items: center;
  gap: 7px;
  padding: 16px 20px;
  font-size: 11px;
  color: rgba(255, 255, 255, 0.42);
  border-top: 1px solid rgba(255, 255, 255, 0.06);
}
.aside-footer em {
  margin-left: auto;
  font-style: normal;
  color: rgba(255, 255, 255, 0.3);
}
.aside-footer-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #0aac23;
  box-shadow: 0 0 0 3px rgba(10, 172, 35, 0.16);
}

.main-content {
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.main-header {
  height: 64px !important;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(8px);
  border-bottom: 1px solid #eef0f5;
  display: flex;
  align-items: center;
  padding: 0 20px;
  flex-shrink: 0;
  z-index: 10;
}

.main-body {
  background-color: #f0f2f8;
  padding: 22px 24px 28px;
  overflow-y: auto;
}

@media (max-width: 768px) {
  .main-body {
    padding: 16px;
  }
}
</style>
