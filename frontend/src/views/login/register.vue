<template>
  <div class="login-wrap">
    <div class="bg-decor">
      <span class="blob blob-1"></span>
      <span class="blob blob-2"></span>
    </div>

    <div class="login-shell">
      <aside v-if="!isMobile" class="brand-panel">
        <div class="brand-logo">
          <span class="brand-mark"><el-icon><Finished /></el-icon></span>
          <span class="brand-name">Task Collab</span>
        </div>
        <h1 class="brand-title">加入协作，<br />从此刻开始</h1>
        <p class="brand-desc">注册后可创建自己的任务、按状态与优先级管理，成为团队的一员。</p>
        <ul class="brand-features">
          <li><el-icon><Select /></el-icon>数据隔离，仅你可见</li>
          <li><el-icon><Select /></el-icon>BCrypt 加密，不存明文</li>
          <li><el-icon><Select /></el-icon>随时登录，跨端可用</li>
        </ul>
      </aside>

      <div class="form-panel">
        <div class="form-header">
          <h2>注册新账号</h2>
          <p>默认角色为普通用户</p>
        </div>

        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" size="large">
          <el-row :gutter="12">
            <el-col :xs="24" :sm="12">
              <el-form-item label="用户名" prop="username">
                <el-input v-model="form.username" placeholder="4-20位字母、数字或下划线" :prefix-icon="User"
                  clearable />
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="12">
              <el-form-item label="昵称" prop="nickname">
                <el-input v-model="form.nickname" placeholder="选填" :prefix-icon="Postcard" clearable />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="12">
            <el-col :xs="24" :sm="12">
              <el-form-item label="密码" prop="password">
                <el-input v-model="form.password" type="password" placeholder="6-32位" :prefix-icon="Lock"
                  show-password />
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="12">
              <el-form-item label="确认密码" prop="confirmPassword">
                <el-input v-model="form.confirmPassword" type="password" placeholder="再次输入密码"
                  :prefix-icon="Lock" show-password />
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item label="邮箱" prop="email">
            <el-input v-model="form.email" placeholder="选填" :prefix-icon="Message" clearable />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" class="login-btn" :loading="loading" @click="handleRegister">
              {{ loading ? '注册中…' : '注 册' }}
            </el-button>
          </el-form-item>
        </el-form>

        <div class="login-footer">
          已有账号？
          <router-link to="/login">返回登录</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { User, Lock, Message, Postcard, Select, Finished } from '@element-plus/icons-vue'
import { register } from '@/api/auth'

const router = useRouter()
const formRef = ref<FormInstance>()
const loading = ref(false)

const isMobile = ref(false)
function checkMobile() {
  isMobile.value = window.innerWidth < 900
}
onMounted(() => {
  checkMobile()
  window.addEventListener('resize', checkMobile)
})
onBeforeUnmount(() => window.removeEventListener('resize', checkMobile))

const form = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  nickname: '',
  email: ''
})

// 前端校验与后端 RegisterDTO 注解规则保持一致，减少无效请求
const rules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { pattern: /^[A-Za-z0-9_]{4,20}$/, message: '用户名需为4-20位字母、数字或下划线', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 32, message: '密码长度需在6-32位之间', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    {
      validator: (_r, value, cb) =>
        value === form.password ? cb() : cb(new Error('两次输入的密码不一致')),
      trigger: 'blur'
    }
  ],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }]
}

async function handleRegister() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      await register({
        username: form.username,
        password: form.password,
        nickname: form.nickname || undefined,
        email: form.email || undefined
      })
      ElMessage.success('注册成功，请登录')
      router.push('/login')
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

.bg-decor {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.blob {
  position: absolute;
  border-radius: 50%;
  filter: blur(70px);
  opacity: 0.5;
}

.blob-1 {
  width: 320px;
  height: 320px;
  background: #00c6a9;
  top: -60px;
  right: -60px;
}

.blob-2 {
  width: 280px;
  height: 280px;
  background: #4facfe;
  bottom: -60px;
  left: -40px;
}

.login-shell {
  position: relative;
  z-index: 1;
  display: flex;
  width: min(940px, 100%);
  background: #fff;
  border-radius: 20px;
  box-shadow: 0 20px 60px rgba(31, 45, 61, 0.14);
  overflow: hidden;
}

.brand-panel {
  flex: 0 0 42%;
  background: linear-gradient(135deg, #4b6cb7 0%, #182848 100%);
  color: #fff;
  padding: 40px 32px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 12px;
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
  font-size: 24px;
  line-height: 1.35;
  margin: 12px 0 4px;
  font-weight: 700;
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

.form-panel {
  flex: 1;
  padding: 36px 36px 28px;
  background: #fff;
}

.form-header {
  margin-bottom: 18px;
}

.form-header h2 {
  margin: 0;
  font-size: 22px;
  font-weight: 700;
  color: var(--text-1);
}

.form-header p {
  margin: 4px 0 0;
  color: var(--text-3);
  font-size: 13px;
}

.login-btn {
  width: 100%;
  letter-spacing: 4px;
  margin-top: 4px;
}

.login-footer {
  text-align: center;
  font-size: 13px;
  color: var(--text-2);
  margin-top: 4px;
}

@media (max-width: 900px) {
  .login-shell {
    width: 100%;
    max-width: 480px;
  }
  .form-panel {
    padding: 28px 22px 22px;
  }
}
</style>
