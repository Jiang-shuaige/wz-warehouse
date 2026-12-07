<template>
  <div class="nav-header">
    <div class="nav-left">
      <button class="hamburger" type="button" @click="emit('toggle-sidebar')">
        <el-icon :size="19">
          <Expand v-if="collapsed" />
          <Fold v-else />
        </el-icon>
      </button>

      <el-breadcrumb separator="/" class="breadcrumb">
        <el-breadcrumb-item :to="{ path: '/dashboard' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item
          v-for="crumb in breadcrumbs"
          :key="crumb.path"
        >
          {{ crumb.title }}
        </el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <div class="nav-right">
      <span class="date-chip">
        <el-icon><Calendar /></el-icon>
        {{ today }}
      </span>

      <el-tag v-if="userStore.userInfo" size="small" effect="plain" round class="role-tag">
        {{ userStore.isAdmin ? '管理员' : '操作员' }}
      </el-tag>

      <el-dropdown trigger="click" @command="handleCommand">
        <span class="user-info">
          <span class="avatar">
            {{ avatarText }}
          </span>
          <span class="user-meta">
            <span class="user-name">{{ userStore.realName || userStore.username || '用户' }}</span>
            <span class="user-role">@{{ userStore.username || 'user' }}</span>
          </span>
          <el-icon size="14" class="arrow"><ArrowDown /></el-icon>
        </span>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="dashboard">
              <el-icon><Odometer /></el-icon>
              返回工作台
            </el-dropdown-item>
            <el-dropdown-item command="logout" divided>
              <el-icon><SwitchButton /></el-icon>
              退出登录
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { Calendar, ArrowDown, Odometer, SwitchButton, Fold, Expand } from '@element-plus/icons-vue'

defineProps({
  collapsed: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['toggle-sidebar'])

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const today = new Date().toLocaleDateString('zh-CN', {
  month: 'long',
  day: 'numeric',
  weekday: 'short'
})

const breadcrumbs = computed(() => {
  return route.matched
    .filter((r) => r.meta && r.meta.title && !r.meta.hidden)
    .map((r) => ({
      path: r.path || '',
      title: r.meta.title
    }))
})

const avatarText = computed(() => {
  const name = userStore.realName || userStore.username || '用'
  return name.slice(0, 1)
})

function handleCommand(command) {
  if (command === 'logout') {
    userStore.logout()
    router.push('/login')
  } else if (command === 'dashboard') {
    router.push('/dashboard')
  }
}
</script>

<style scoped>
.nav-header {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.nav-left {
  display: flex;
  align-items: center;
  gap: 14px;
  min-width: 0;
}

.hamburger {
  width: 36px;
  height: 36px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border: 1px solid #eef0f5;
  border-radius: 10px;
  background: #fff;
  color: #5b6472;
  cursor: pointer;
  transition: all 0.2s ease;
}
.hamburger:hover {
  color: var(--brand-500);
  border-color: #cddff7;
  background: #f6faff;
}

.breadcrumb {
  font-size: 13px;
}

.nav-right {
  display: flex;
  align-items: center;
  gap: 14px;
}

.date-chip {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 5px 11px;
  border-radius: 999px;
  background: #f6f8fb;
  color: #8a9099;
  font-size: 12px;
}

.role-tag {
  font-weight: 500;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 9px;
  cursor: pointer;
  padding: 5px 8px 5px 5px;
  border-radius: 12px;
  transition: background 0.2s ease;
}
.user-info:hover {
  background: #f6f8fb;
}

.avatar {
  width: 34px;
  height: 34px;
  border-radius: 10px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #3b82f6, #2563b8);
  color: #fff;
  font-size: 14px;
  font-weight: 600;
  flex-shrink: 0;
}

.user-meta {
  display: flex;
  flex-direction: column;
  line-height: 1.25;
}
.user-name {
  font-size: 13px;
  font-weight: 600;
  color: #1f2937;
  max-width: 110px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.user-role {
  font-size: 10.5px;
  color: #9aa0a8;
}
.arrow {
  color: #9aa0a8;
}

@media (max-width: 768px) {
  .date-chip,
  .role-tag,
  .user-meta {
    display: none;
  }
}
</style>
