<template>
  <div class="login-page">
    <div class="login-shell">
      <!-- 品牌区 -->
      <aside class="login-brand">
        <div class="brand-top">
          <div class="brand-logo">
            <el-icon :size="26"><Box /></el-icon>
          </div>
          <span class="brand-name">WZ WAREHOUSE</span>
        </div>

        <div class="brand-main">
          <h1>物资库存储<br />管理系统</h1>
          <p>面向中小型仓库的一体化物资管理平台，让每一件物资的流向都清晰可查。</p>

          <ul class="brand-points">
            <li>
              <el-icon><DataLine /></el-icon>
              <span>实时库存看板与可视化统计报表</span>
            </li>
            <li>
              <el-icon><Bell /></el-icon>
              <span>低库存自动预警，避免断货风险</span>
            </li>
            <li>
              <el-icon><Lock /></el-icon>
              <span>JWT 认证 + 角色权限控制</span>
            </li>
          </ul>
        </div>

        <div class="brand-footer">
          <span>Vue 3</span>
          <span>·</span>
          <span>Element Plus</span>
          <span>·</span>
          <span>ECharts</span>
          <span>·</span>
          <span>Spring Boot</span>
        </div>
      </aside>

      <!-- 登录区 -->
      <section class="login-panel">
        <div class="login-head">
          <span class="login-eyebrow">SIGN IN</span>
          <h2>欢迎回来</h2>
          <p>请登录后继续管理仓库物资</p>
        </div>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-width="0"
          size="large"
          @submit.prevent="handleLogin"
        >
          <el-form-item prop="username">
            <el-input
              v-model="form.username"
              placeholder="用户名"
              :prefix-icon="User"
              autocomplete="username"
              autofocus
            />
          </el-form-item>
          <el-form-item prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="密码"
              :prefix-icon="Lock"
              autocomplete="current-password"
              show-password
              @keyup.enter="handleLogin"
            />
          </el-form-item>
          <el-form-item>
            <el-button
              type="primary"
              :loading="loading"
              class="login-button"
              native-type="submit"
            >
              {{ loading ? '登录中...' : '登 录' }}
            </el-button>
          </el-form-item>
        </el-form>

        <div class="demo-accounts">
          <div class="demo-title">
            <span>演示账号</span>
            <em>点击自动填入</em>
          </div>
          <button type="button" class="demo-item" @click="fillDemo('admin', 'admin123')">
            <span class="demo-role">管理员</span>
            <code>admin / admin123</code>
          </button>
          <button type="button" class="demo-item" @click="fillDemo('operator', 'oper123')">
            <span class="demo-role operator">操作员</span>
            <code>operator / oper123</code>
          </button>
        </div>

        <div v-if="isMock" class="mock-badge">
          <span class="mock-dot"></span>
          当前为演示模式，使用前端内置 Mock 数据，无需后端服务
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Box, DataLine, Bell } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const isMock = import.meta.env.VITE_USE_MOCK === 'true'

const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

function fillDemo(username, password) {
  form.username = username
  form.password = password
  ElMessage.success('已填入演示账号，点击登录即可')
}

async function handleLogin() {
  if (loading.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await userStore.login(form.username, form.password)
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } catch (err) {
    ElMessage.error(err?.message || '登录失败，请检查用户名和密码')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
  background:
    radial-gradient(60% 80% at 12% 18%, rgba(37, 125, 224, 0.16) 0%, rgba(37, 125, 224, 0) 60%),
    radial-gradient(50% 70% at 88% 82%, rgba(0, 184, 148, 0.14) 0%, rgba(0, 184, 148, 0) 60%),
    #eef2f8;
}
.login-page::before {
  content: '';
  position: fixed;
  inset: 0;
  background-image:
    linear-gradient(rgba(31, 45, 61, 0.035) 1px, transparent 1px),
    linear-gradient(90deg, rgba(31, 45, 61, 0.035) 1px, transparent 1px);
  background-size: 42px 42px;
  pointer-events: none;
  mask-image: radial-gradient(circle at center, #000 20%, transparent 78%);
}

.login-shell {
  position: relative;
  z-index: 1;
  width: min(1000px, 100%);
  min-height: 600px;
  display: grid;
  grid-template-columns: 1.05fr 1fr;
  border-radius: 24px;
  overflow: hidden;
  background: #fff;
  box-shadow: 0 30px 80px rgba(20, 41, 74, 0.18);
  animation: shell-in 0.5s cubic-bezier(0.22, 1, 0.36, 1) both;
}
@keyframes shell-in {
  from { opacity: 0; transform: translateY(18px) scale(0.99); }
  to { opacity: 1; transform: translateY(0) scale(1); }
}

/* ---------- 品牌区 ---------- */
.login-brand {
  position: relative;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  padding: 40px 44px;
  color: #fff;
  overflow: hidden;
  background:
    radial-gradient(120% 90% at 88% 6%, rgba(96, 165, 250, 0.42) 0%, rgba(96, 165, 250, 0) 46%),
    radial-gradient(100% 80% at 0% 100%, rgba(45, 212, 191, 0.3) 0%, rgba(45, 212, 191, 0) 44%),
    linear-gradient(135deg, #122444 0%, #1d3f74 55%, #2563b8 100%);
}
.login-brand::after {
  content: '';
  position: absolute;
  right: -90px;
  bottom: -110px;
  width: 300px;
  height: 300px;
  border-radius: 50%;
  border: 1px solid rgba(255, 255, 255, 0.14);
  box-shadow: inset 0 0 0 52px rgba(255, 255, 255, 0.04);
}
.brand-top {
  display: flex;
  align-items: center;
  gap: 12px;
  position: relative;
  z-index: 1;
}
.brand-logo {
  width: 46px;
  height: 46px;
  border-radius: 13px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.13);
  border: 1px solid rgba(255, 255, 255, 0.2);
}
.brand-name {
  font-size: 12px;
  letter-spacing: 2.6px;
  color: rgba(255, 255, 255, 0.7);
  font-weight: 600;
}
.brand-main {
  position: relative;
  z-index: 1;
}
.brand-main h1 {
  margin: 0 0 18px;
  font-size: 38px;
  line-height: 1.22;
  font-weight: 700;
  letter-spacing: 0.5px;
}
.brand-main p {
  margin: 0 0 30px;
  font-size: 14px;
  line-height: 1.8;
  color: rgba(255, 255, 255, 0.72);
  max-width: 330px;
}
.brand-points {
  list-style: none;
  margin: 0;
  padding: 0;
  display: flex;
  flex-direction: column;
  gap: 15px;
}
.brand-points li {
  display: flex;
  align-items: center;
  gap: 11px;
  font-size: 13.5px;
  color: rgba(255, 255, 255, 0.88);
}
.brand-points .el-icon {
  width: 30px;
  height: 30px;
  border-radius: 9px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.1);
  color: #9ec5ff;
  flex-shrink: 0;
}
.brand-footer {
  position: relative;
  z-index: 1;
  display: flex;
  gap: 9px;
  font-size: 11.5px;
  letter-spacing: 0.6px;
  color: rgba(255, 255, 255, 0.48);
}

/* ---------- 登录区 ---------- */
.login-panel {
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 48px 52px;
}
.login-head {
  margin-bottom: 28px;
}
.login-eyebrow {
  font-size: 11px;
  letter-spacing: 2.4px;
  color: #9aa0a8;
  font-weight: 600;
}
.login-head h2 {
  margin: 8px 0 6px;
  font-size: 26px;
  font-weight: 700;
  color: #1f2937;
}
.login-head p {
  margin: 0;
  font-size: 13.5px;
  color: #9aa0a8;
}
.login-panel :deep(.el-form-item) {
  margin-bottom: 20px;
}
.login-panel :deep(.el-input__wrapper) {
  border-radius: 11px;
  padding: 4px 14px;
  box-shadow: 0 0 0 1px #e6e9ef inset;
}
.login-panel :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1.5px #257de0 inset;
}
.login-button {
  width: 100%;
  height: 46px;
  border-radius: 11px;
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 2px;
  background: linear-gradient(120deg, #1d3f74, #2563b8);
  border: none;
}
.login-button:hover {
  background: linear-gradient(120deg, #234a88, #2e70cc);
}

.demo-accounts {
  margin-top: 6px;
  padding-top: 20px;
  border-top: 1px dashed #e6e9ef;
}
.demo-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 10px;
}
.demo-title span {
  font-size: 12.5px;
  font-weight: 600;
  color: #5b6472;
}
.demo-title em {
  font-style: normal;
  font-size: 11px;
  color: #9aa0a8;
}
.demo-item {
  width: 100%;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  margin-bottom: 8px;
  border-radius: 10px;
  border: 1px solid #eef0f5;
  background: #fafbfc;
  cursor: pointer;
  transition: all 0.2s ease;
  font-family: inherit;
}
.demo-item:hover {
  border-color: #cddff7;
  background: #f4f8ff;
  transform: translateX(2px);
}
.demo-role {
  flex-shrink: 0;
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 999px;
  background: #e8f1fd;
  color: #257de0;
  font-weight: 600;
}
.demo-role.operator {
  background: #f0f0f5;
  color: #6a4ce2;
}
.demo-item code {
  font-size: 12px;
  color: #5b6472;
  letter-spacing: 0.2px;
}
.mock-badge {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 18px;
  padding: 9px 12px;
  border-radius: 9px;
  background: #f0f9f4;
  border: 1px solid #d8f0e2;
  font-size: 11.5px;
  color: #2f7d52;
  line-height: 1.5;
}
.mock-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: #0aac23;
  box-shadow: 0 0 0 3px rgba(10, 172, 35, 0.15);
  flex-shrink: 0;
}

@media (max-width: 900px) {
  .login-shell {
    grid-template-columns: 1fr;
    max-width: 460px;
    min-height: auto;
  }
  .login-brand {
    padding: 30px 32px;
    gap: 22px;
  }
  .brand-main h1 {
    font-size: 28px;
  }
  .brand-main p,
  .brand-points {
    display: none;
  }
  .brand-footer {
    display: none;
  }
  .login-panel {
    padding: 32px;
  }
}
</style>
