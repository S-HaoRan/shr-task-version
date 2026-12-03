<template>
  <div class="login-wrap">
    <!-- 背景装饰层：柔和径向渐变 + 光斑 -->
    <div class="bg-decor">
      <span class="blob blob-1"></span>
      <span class="blob blob-2"></span>
      <span class="blob blob-3"></span>
    </div>

    <div class="login-shell">
      <!-- 左侧品牌区（窄屏隐藏） -->
      <aside v-if="!isMobile" class="brand-panel">
        <div class="brand-logo">
          <span class="brand-mark"><el-icon><Finished /></el-icon></span>
          <span class="brand-name">Task Collab</span>
        </div>
        <h1 class="brand-title">让每一次协作<br />都被清晰追踪</h1>
        <p class="brand-desc">面向小团队的轻量任务协作系统，支持角色权限、批量筛选与统计。</p>
        <ul class="brand-features">
          <li><el-icon><Select /></el-icon>任务分配与状态流转</li>
          <li><el-icon><Select /></el-icon>多维度筛选与排序</li>
          <li><el-icon><Select /></el-icon>管理员视图与用户统计</li>
        </ul>
      </aside>

      <!-- 右侧登录卡 -->
      <div class="form-panel">
        <div class="form-header">
          <h2>欢迎回来</h2>
          <p>登录后即可管理你的任务</p>
        </div>

        <el-form ref="formRef" :model="form" :rules="rules" size="large" @keyup.enter="handleLogin">
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="请输入用户名" :prefix-icon="User" clearable />
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="form.password" type="password" placeholder="请输入密码" :prefix-icon="Lock"
              show-password clearable />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" class="login-btn" :loading="loading" @click="handleLogin">
              {{ loading ? '登录中…' : '登 录' }}
            </el-button>
          </el-form-item>
        </el-form>

        <div class="login-footer">
          还没有账号？
          <router-link to="/register">立即注册</router-link>
        </div>

        <el-alert type="info" :closable="false" class="tip"
          title="演示账号：admin/admin123（管理员）、alice/user123、bob/user123（普通用户）" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { User, Lock, Select, Finished } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/modules/user'
import type { LoginForm } from '@/types'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const formRef = ref<FormInstance>()
const loading = ref(false)
const form = reactive<LoginForm>({ username: '', password: '' })

const isMobile = ref(false)
function checkMobile() {
  isMobile.value = window.innerWidth < 900
}
onMounted(() => {
  checkMobile()
  window.addEventListener('resize', checkMobile)
})
onBeforeUnmount(() => window.removeEventListener('resize', checkMobile))

const rules: FormRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function handleLogin() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      await userStore.login(form)
      ElMessage.success('登录成功')
      const redirect = (route.query.redirect as string) || '/'
      router.push(redirect)
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.login-wrap {
  position: relative;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #eef4ff 0%, #f5f7fb 45%, #e6f7f4 100%);
  overflow: hidden;
  padding: 24px;
}

/* ===== 背景光斑 ===== */
.bg-decor {
  position: absolute;
  inset: 0;
  pointer-events: none;
  overflow: hidden;
}

.blob {
  position: absolute;
  border-radius: 50%;
  filter: blur(70px);
  opacity: 0.55;
  animation: floaty 12s ease-in-out infinite;
}

.blob-1 {
  width: 340px;
  height: 340px;
  background: #4facfe;
  top: -80px;
  left: -60px;
}

.blob-2 {
  width: 280px;
  height: 280px;
  background: #00c6a9;
  bottom: -80px;
  right: -50px;
  animation-delay: -4s;
}

.blob-3 {
  width: 220px;
  height: 220px;
  background: #a78bfa;
  top: 40%;
  right: 30%;
  opacity: 0.35;
  animation-delay: -8s;
}

@keyframes floaty {
  0%,
  100% {
    transform: translate(0, 0);
  }
  50% {
    transform: translate(20px, -20px);
  }
}

/* ===== 双栏卡片 ===== */
.login-shell {
  position: relative;
  z-index: 1;
  display: flex;
  width: min(880px, 100%);
  min-height: 480px;
  background: #fff;
  border-radius: 20px;
  box-shadow: 0 20px 60px rgba(31, 45, 61, 0.14);
  overflow: hidden;
}

.brand-panel {
  flex: 1;
  background: linear-gradient(135deg, #4b6cb7 0%, #182848 100%);
  color: #fff;
  padding: 40px 36px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 14px;
  position: relative;
  overflow: hidden;
}

.brand-panel::after {
  content: '';
  position: absolute;
  right: -80px;
  bottom: -80px;
  width: 220px;
  height: 220px;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 50%;
}

.brand-logo {
  display: flex;
  align-items: center;
  gap: 10px;
}

.brand-mark {
  width: 34px;
  height: 34px;
  border-radius: 10px;
  background: linear-gradient(135deg, #4facfe 0%, #00c6a9 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.18);
  flex-shrink: 0;
}

.brand-mark .el-icon {
  font-size: 22px;
}

.brand-name {
  font-size: 14px;
  letter-spacing: 1.2px;
  opacity: 0.85;
}

.brand-title {
  font-size: 26px;
  line-height: 1.35;
  margin: 12px 0 4px;
  font-weight: 700;
  letter-spacing: 0.5px;
}

.brand-desc {
  margin: 0;
  color: rgba(255, 255, 255, 0.7);
  font-size: 13px;
  line-height: 1.7;
}

.brand-features {
  list-style: none;
  padding: 0;
  margin: 14px 0 0;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.85);
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.brand-features li {
  display: flex;
  align-items: center;
  gap: 8px;
}

.brand-features .el-icon {
  color: #4ade80;
}

/* ===== 表单区 ===== */
.form-panel {
  flex: 1;
  padding: 44px 40px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  background: #fff;
}

.form-header {
  margin-bottom: 22px;
}

.form-header h2 {
  margin: 0;
  font-size: 22px;
  font-weight: 700;
  color: var(--text-1);
  letter-spacing: 0.3px;
}

.form-header p {
  margin: 6px 0 0;
  color: var(--text-3);
  font-size: 13px;
}

.login-btn {
  width: 100%;
  letter-spacing: 4px;
}

.login-footer {
  text-align: center;
  font-size: 13px;
  color: var(--text-2);
  margin-top: 4px;
  margin-bottom: 14px;
}

.tip {
  font-size: 12px;
  border-radius: var(--radius-md);
}

/* ===== 窄屏：隐藏品牌栏，卡片自适应 ===== */
@media (max-width: 900px) {
  .login-shell {
    width: 100%;
    max-width: 440px;
    min-height: auto;
  }

  .form-panel {
    padding: 32px 24px;
  }
}
</style>
