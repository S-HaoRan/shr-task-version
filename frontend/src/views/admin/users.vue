<template>
  <div class="page-container">
    <el-card shadow="never" class="toolbar">
      <el-form :inline="true" :model="query" @submit.prevent class="filter-form">
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="用户名/昵称" :prefix-icon="Search" clearable
            style="width: 200px" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width: 130px">
            <el-option label="正常" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="query.role" placeholder="全部" clearable style="width: 130px">
            <el-option label="普通用户" value="USER" />
            <el-option label="管理员" value="ADMIN" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <div>
            <div class="card-title">用户统计</div>
            <div class="card-title-desc">汇总每位成员的任务完成度，可查看详情或调整账号状态</div>
          </div>
        </div>
      </template>

      <el-table v-loading="loading" :data="list" stripe class="admin-table">
        <el-table-column prop="username" label="用户名" min-width="130">
          <template #default="{ row }">
            <div class="user-cell">
              <span class="avatar-mini">{{ (row.nickname || row.username || '?').slice(0, 1).toUpperCase() }}</span>
              <div class="user-cell-text">
                <div class="user-cell-name">{{ row.username }}</div>
                <div v-if="row.nickname" class="user-cell-nick">{{ row.nickname }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="角色" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="row.role === 'ADMIN' ? 'danger' : 'info'" effect="light">
              {{ row.role === 'ADMIN' ? '管理员' : '普通用户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" effect="light">
              {{ row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="total" label="任务总数" width="110" align="center">
          <template #default="{ row }">
            <span class="num-strong">{{ row.total }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="completed" label="已完成" width="100" align="center">
          <template #default="{ row }">
            <span class="num-strong num-success">{{ row.completed }}</span>
          </template>
        </el-table-column>
        <el-table-column label="完成率" min-width="200">
          <template #default="{ row }">
            <el-progress :percentage="row.completionRate" :stroke-width="10"
              :color="progressColor(row.completionRate)" :show-text="true" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="170" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" :icon="View" @click="handleView(row)">查看</el-button>
            <el-button v-if="row.status === 1" link type="danger" :icon="CircleClose"
              @click="handleToggle(row, 0)">禁用</el-button>
            <el-button v-else link type="success" :icon="CircleCheck"
              @click="handleToggle(row, 1)">启用</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="暂无用户数据" :image-size="80" />
        </template>
      </el-table>

      <el-pagination class="pager" background layout="total, prev, pager, next" :total="total"
        v-model:current-page="query.page" :page-size="query.size" @current-change="getList" />
    </el-card>

    <!-- 用户详情弹窗 -->
    <el-dialog v-model="detailVisible" title="用户信息" width="560px">
      <div v-loading="detailLoading" class="detail-wrap">
        <div class="detail-hero">
          <div class="detail-avatar">{{ avatarText }}</div>
          <div class="detail-hero-info">
            <div class="detail-hero-name">{{ detail?.nickname || detail?.username || '-' }}</div>
            <div class="detail-hero-sub">
              <el-tag :type="detail?.role === 'ADMIN' ? 'danger' : 'info'" effect="light" size="small">
                {{ detail?.roleText }}
              </el-tag>
              <el-tag :type="detail?.status === 1 ? 'success' : 'info'" effect="light" size="small">
                {{ detail?.statusText }}
              </el-tag>
              <span class="text-muted" style="margin-left: 4px">{{ detail?.username }}</span>
            </div>
          </div>
        </div>

        <el-descriptions :column="2" border size="default" class="detail-desc">
          <el-descriptions-item label="邮箱">{{ detail?.email || '-' }}</el-descriptions-item>
          <el-descriptions-item label="注册时间">{{ detail?.createTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="任务总数">{{ detail?.total ?? 0 }}</el-descriptions-item>
          <el-descriptions-item label="已完成">{{ detail?.completed ?? 0 }}</el-descriptions-item>
          <el-descriptions-item label="完成率" :span="2">
            <el-progress :percentage="detail?.completionRate ?? 0" :stroke-width="10"
              :color="progressColor(detail?.completionRate ?? 0)" />
          </el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <el-button type="primary" @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, reactive, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, View, CircleCheck, CircleClose } from '@element-plus/icons-vue'
import { listUserStats, changeUserStatus, getUserDetail, type UserQuery } from '@/api/admin'
import type { UserStatVO, UserDetailVO } from '@/types'

const loading = ref(false)
const list = ref<UserStatVO[]>([])
const total = ref(0)
const query = reactive<UserQuery>({ page: 1, size: 10, keyword: '', status: undefined, role: undefined })

async function getList() {
  loading.value = true
  try {
    const res = await listUserStats({
      page: query.page,
      size: query.size,
      keyword: query.keyword || undefined,
      status: query.status,
      role: query.role || undefined
    })
    list.value = res.records
    total.value = res.total
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  query.page = 1
  getList()
}
function handleReset() {
  query.keyword = ''
  query.status = undefined
  query.role = undefined
  query.page = 1
  getList()
}

async function handleToggle(row: UserStatVO, status: number) {
  const action = status === 1 ? '启用' : '禁用'
  await ElMessageBox.confirm(`确定要${action}用户「${row.username}」吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
  await changeUserStatus(row.userId, status)
  ElMessage.success(`已${action}`)
  getList()
}

// ---- 用户详情弹窗 ----
const detailVisible = ref(false)
const detailLoading = ref(false)
const detail = ref<UserDetailVO | null>(null)

const avatarText = computed(() => {
  const name = detail.value?.nickname || detail.value?.username || '?'
  return name.slice(0, 1).toUpperCase()
})

async function handleView(row: UserStatVO) {
  detail.value = null
  detailVisible.value = true
  detailLoading.value = true
  try {
    detail.value = await getUserDetail(row.userId)
  } finally {
    detailLoading.value = false
  }
}

// 完成率的颜色分级，比默认单色更直观
function progressColor(rate: number) {
  if (rate >= 80) return '#22c55e'
  if (rate >= 50) return '#4facfe'
  if (rate >= 20) return '#f59e0b'
  return '#ef4444'
}

onMounted(getList)
</script>

<style scoped>
.filter-form :deep(.el-form-item) {
  margin-bottom: 8px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 12px;
}

.user-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.avatar-mini {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: linear-gradient(135deg, #4facfe 0%, #00c6a9 100%);
  color: #fff;
  font-weight: 600;
  font-size: 13px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.user-cell-text {
  display: flex;
  flex-direction: column;
  line-height: 1.25;
  min-width: 0;
}

.user-cell-name {
  color: var(--text-1);
  font-weight: 500;
}

.user-cell-nick {
  color: var(--text-3);
  font-size: 12px;
}

.num-strong {
  font-weight: 600;
  color: var(--text-1);
}

.num-success {
  color: #15803d;
}

.admin-table :deep(.el-table__row) {
  height: 52px;
}

.pager {
  margin-top: 16px;
  justify-content: flex-end;
}

/* 详情弹窗 */
.detail-wrap {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.detail-hero {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px 16px;
  background: linear-gradient(135deg, rgba(79, 172, 254, 0.08) 0%, rgba(0, 198, 169, 0.06) 100%);
  border-radius: var(--radius-md);
}

.detail-avatar {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: linear-gradient(135deg, #4facfe 0%, #00c6a9 100%);
  color: #fff;
  font-weight: 700;
  font-size: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.detail-hero-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.detail-hero-name {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-1);
}

.detail-hero-sub {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
}
</style>
