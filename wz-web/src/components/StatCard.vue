<template>
  <el-card shadow="never" class="stat-card" :style="{ '--accent': color }">
    <div class="stat-card-accent"></div>
    <div class="stat-card-content">
      <div class="stat-card-icon">
        <el-icon :size="26"><component :is="iconComponent" /></el-icon>
      </div>
      <div class="stat-card-info">
        <div class="stat-card-title">{{ title }}</div>
        <div class="stat-card-value">
          {{ formattedValue }}<span v-if="suffix" class="stat-card-suffix">{{ suffix }}</span>
        </div>
        <div v-if="hint" class="stat-card-hint">{{ hint }}</div>
      </div>
    </div>
  </el-card>
</template>

<script setup>
import { computed } from 'vue'
import * as Icons from '@element-plus/icons-vue'

const props = defineProps({
  title: { type: String, required: true },
  value: { type: [Number, String], required: true },
  icon: { type: String, default: 'InfoFilled' },
  color: { type: String, default: '#257de0' },
  suffix: { type: String, default: '' },
  hint: { type: String, default: '' }
})

const iconComponent = computed(() => Icons[props.icon] || Icons.InfoFilled)

const formattedValue = computed(() => {
  const value = props.value
  if (typeof value === 'number' || /^\d+(\.\d+)?$/.test(String(value))) {
    return Number(value).toLocaleString('zh-CN')
  }
  return value
})
</script>

<style scoped>
.stat-card {
  position: relative;
  border-radius: 16px;
  border: 1px solid #eef0f5;
  overflow: hidden;
  transition: transform 0.25s ease, box-shadow 0.25s ease;
}
.stat-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 12px 28px rgba(31, 45, 61, 0.08);
}
.stat-card-accent {
  position: absolute;
  inset: 0 0 auto 0;
  height: 3px;
  background: linear-gradient(90deg, var(--accent), color-mix(in srgb, var(--accent) 35%, #ffffff));
}
.stat-card-content {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 4px 2px;
}
.stat-card-icon {
  width: 54px;
  height: 54px;
  border-radius: 15px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  color: var(--accent);
  background: color-mix(in srgb, var(--accent) 12%, #ffffff);
}
.stat-card-info {
  flex: 1;
  min-width: 0;
}
.stat-card-title {
  font-size: 13px;
  color: #8a9099;
  margin-bottom: 4px;
}
.stat-card-value {
  font-size: 30px;
  font-weight: 700;
  line-height: 1.15;
  color: #1f2937;
  letter-spacing: -0.5px;
}
.stat-card-suffix {
  margin-left: 4px;
  font-size: 13px;
  font-weight: 500;
  color: #9aa0a8;
  letter-spacing: 0;
}
.stat-card-hint {
  margin-top: 4px;
  font-size: 12px;
  color: #9aa0a8;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
</style>
