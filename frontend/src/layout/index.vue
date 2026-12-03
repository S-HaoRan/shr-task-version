<template>
  <el-container class="app-layout">
    <!-- 桌面端：固定侧边栏；移动端：抽屉式 -->
    <el-aside v-if="!isMobile" width="220px" class="app-aside">
      <div class="logo">
        <div class="logo-mark"><el-icon><Finished /></el-icon></div>
        <div class="logo-text">
          <span class="logo-title">任务协作</span>
          <span class="logo-sub">Task Collab</span>
        </div>
      </div>
      <el-menu :default-active="route.path" router class="app-menu">
        <!-- 管理员不需要「我的任务」入口，仅普通用户可见 -->
        <el-menu-item v-if="!userStore.isAdmin" index="/tasks">
          <el-icon><List /></el-icon>
          <template #title>我的任务</template>
        </el-menu-item>
        <template v-if="userStore.isAdmin">
          <el-menu-item index="/admin/users">
            <el-icon><User /></el-icon>
            <template #title>用户统计</template>
          </el-menu-item>
          <el-menu-item index="/admin/tasks">
            <el-icon><Files /></el-icon>
            <template #title>全站任务</template>
          </el-menu-item>
        </template>
      </el-menu>
      <div class="aside-footer">v1.0 · Demo</div>
    </el-aside>

    <el-drawer v-else v-model="drawerVisible" direction="ltr" size="240px" :with-header="false"
      class="app-drawer">
      <div class="logo logo--dark">
        <div class="logo-mark"><el-icon><Finished /></el-icon></div>
        <div class="logo-text">
          <span class="logo-title">任务协作</span>
          <span class="logo-sub">Task Collab</span>
        </div>
      </div>
      <el-menu :default-active="route.path" router class="app-menu" @select="drawerVisible = false">
        <!-- 管理员不需要「我的任务」入口，仅普通用户可见 -->
        <el-menu-item v-if="!userStore.isAdmin" index="/tasks">
          <el-icon><List /></el-icon>
          <template #title>我的任务</template>
        </el-menu-item>
        <template v-if="userStore.isAdmin">
          <el-menu-item index="/admin/users">
            <el-icon><User /></el-icon>
            <template #title>用户统计</template>
          </el-menu-item>
          <el-menu-item index="/admin/tasks">
            <el-icon><Files /></el-icon>
            <template #title>全站任务</template>
          </el-menu-item>
        </template>
      </el-menu>
    </el-drawer>

    <el-container>
      <el-header class="app-header" height="60px">
        <div class="header-left">
          <el-button v-if="isMobile" text :icon="Expand" class="drawer-btn"
            @click="drawerVisible = true" />
          <div class="title-block">
            <div class="page-title">{{ currentTitle }}</div>
            <div v-if="!isMobile" class="page-desc">{{ currentDesc }}</div>
          </div>
        </div>
        <el-dropdown @command="handleCommand" trigger="click">
          <span class="user-info">
            <div class="avatar-circle">{{ avatarText }}</div>
            <div v-if="!isMobile" class="user-meta">
              <div class="user-name">{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}</div>
              <div class="user-role">{{ userStore.userInfo?.roleText }}</div>
            </div>
            <el-icon v-if="!isMobile" class="caret"><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="logout" :icon="SwitchButton">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </el-header>

      <el-main class="app-main">
        <router-view v-slot="{ Component }">
          <transition name="fade-slide" mode="out-in">
            <keep-alive :include="['MyTasks']">
              <component :is="Component" />
            </keep-alive>
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'
import { List, User, Files, ArrowDown, Expand, SwitchButton, Finished } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/modules/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const currentTitle = computed(() => (route.meta.title as string) || '任务协作系统')
const currentDesc = computed(() => DESC_MAP[currentTitle.value] || '')
const avatarText = computed(() => {
  const name = userStore.userInfo?.nickname || userStore.userInfo?.username || '?'
  return name.slice(0, 1).toUpperCase()
})

const DESC_MAP: Record<string, string> = {
  '我的任务': '管理你负责的所有事项',
  '用户统计': '查看每个成员的任务完成情况',
  '全站任务': '跨用户浏览与筛选所有任务'
}

// ---- 响应式：小屏折叠为抽屉 ----
const MOBILE_BREAKPOINT = 768
const isMobile = ref(false)
const drawerVisible = ref(false)

function checkMobile() {
  isMobile.value = window.innerWidth < MOBILE_BREAKPOINT
  if (!isMobile.value) drawerVisible.value = false
}

onMounted(() => {
  checkMobile()
  window.addEventListener('resize', checkMobile)
})
onBeforeUnmount(() => window.removeEventListener('resize', checkMobile))

async function handleCommand(cmd: string) {
  if (cmd === 'logout') {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await userStore.logout()
    ElMessage.success('已退出登录')
    router.push('/login')
  }
}
</script>

<style scoped>
.app-layout {
  height: 100%;
}

/* ================= 侧边栏 ================= */
.app-aside {
  background: linear-gradient(180deg, #1f2d3d 0%, #263547 100%);
  display: flex;
  flex-direction: column;
  box-shadow: 2px 0 12px rgba(0, 0, 0, 0.06);
  z-index: 2;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0 18px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
  flex-shrink: 0;
}

.logo-mark {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  background: linear-gradient(135deg, #4facfe 0%, #00c6a9 100%);
  color: #fff;
  font-size: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 10px rgba(79, 172, 254, 0.35);
  flex-shrink: 0;
}

.logo-mark .el-icon {
  font-size: 20px;
}

.logo-text {
  display: flex;
  flex-direction: column;
  line-height: 1.2;
}

.logo-title {
  color: #fff;
  font-size: 15px;
  font-weight: 600;
}

.logo-sub {
  color: rgba(255, 255, 255, 0.45);
  font-size: 11px;
  letter-spacing: 0.4px;
}

.app-menu {
  border-right: none;
  background: transparent;
  flex: 1;
  padding: 8px 10px;
}

.app-menu :deep(.el-menu-item) {
  height: 44px;
  line-height: 44px;
  border-radius: 8px;
  margin-bottom: 4px;
  color: rgba(255, 255, 255, 0.72);
  transition: background 0.18s ease, color 0.18s ease;
}

.app-menu :deep(.el-menu-item:hover) {
  background: rgba(255, 255, 255, 0.06) !important;
  color: #fff !important;
}

.app-menu :deep(.el-menu-item.is-active) {
  background: linear-gradient(90deg, rgba(79, 172, 254, 0.18) 0%, rgba(0, 198, 169, 0.12) 100%) !important;
  color: #fff !important;
  position: relative;
}

.app-menu :deep(.el-menu-item.is-active::before) {
  content: '';
  position: absolute;
  left: 0;
  top: 12px;
  bottom: 12px;
  width: 3px;
  border-radius: 0 3px 3px 0;
  background: linear-gradient(180deg, #4facfe, #00c6a9);
}

.aside-footer {
  padding: 14px 18px;
  color: rgba(255, 255, 255, 0.35);
  font-size: 12px;
  letter-spacing: 0.4px;
  border-top: 1px solid rgba(255, 255, 255, 0.05);
}

/* ================= Drawer (mobile) ================= */
.app-drawer :deep(.el-drawer__body) {
  padding: 0;
  background: linear-gradient(180deg, #1f2d3d 0%, #263547 100%);
  display: flex;
  flex-direction: column;
}
.app-drawer .logo--dark {
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
}

/* ================= 头部 ================= */
.app-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: saturate(180%) blur(6px);
  border-bottom: 1px solid var(--divider);
  padding: 0 20px;
  position: sticky;
  top: 0;
  z-index: 5;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 0;
}

.drawer-btn {
  font-size: 20px;
}

.title-block {
  display: flex;
  flex-direction: column;
  line-height: 1.3;
  min-width: 0;
}

.page-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-1);
  letter-spacing: 0.2px;
}

.page-desc {
  font-size: 12px;
  color: var(--text-3);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 4px 10px 4px 4px;
  border-radius: 24px;
  transition: background 0.18s ease;
  outline: none;
}

.user-info:hover {
  background: rgba(0, 0, 0, 0.04);
}

.avatar-circle {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  background: linear-gradient(135deg, #4facfe 0%, #00c6a9 100%);
  color: #fff;
  font-weight: 600;
  font-size: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 6px rgba(79, 172, 254, 0.3);
}

.user-meta {
  display: flex;
  flex-direction: column;
  line-height: 1.25;
}

.user-name {
  font-size: 13px;
  color: var(--text-1);
  font-weight: 500;
}

.user-role {
  font-size: 11px;
  color: var(--text-3);
}

.caret {
  color: var(--text-3);
  font-size: 12px;
}

/* ================= 主内容 ================= */
.app-main {
  background: var(--bg);
  padding: 20px;
  overflow-y: auto;
}

/* ================= 路由切换动画 ================= */
.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: opacity 0.22s ease, transform 0.22s ease;
}

.fade-slide-enter-from {
  opacity: 0;
  transform: translateY(6px);
}

.fade-slide-leave-to {
  opacity: 0;
  transform: translateY(-4px);
}
</style>
