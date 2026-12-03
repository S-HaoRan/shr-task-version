<template>
  <div class="page-container">
    <el-card shadow="never" class="toolbar">
      <el-form :inline="true" :model="query" @submit.prevent>
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="用户名/昵称" clearable style="width: 180px"
            @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width: 120px">
            <el-option label="正常" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="query.role" placeholder="全部" clearable style="width: 120px">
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
      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="username" label="用户名" min-width="120" />
        <el-table-column prop="nickname" label="昵称" min-width="120" />
        <el-table-column label="角色" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.role === 'ADMIN' ? 'danger' : 'info'">
              {{ row.role === 'ADMIN' ? '管理员' : '普通用户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="total" label="任务总数" width="90" align="center" />
        <el-table-column prop="completed" label="已完成" width="90" align="center" />
        <el-table-column label="完成率" min-width="180">
          <template #default="{ row }">
            <el-progress :percentage="row.completionRate" :stroke-width="14" text-inside />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleView(row)">查看</el-button>
            <el-button v-if="row.status === 1" link type="danger" @click="handleToggle(row, 0)">禁用</el-button>
            <el-button v-else link type="success" @click="handleToggle(row, 1)">启用</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination class="pager" background layout="total, prev, pager, next" :total="total"
        v-model:current-page="query.page" :page-size="query.size" @current-change="getList" />
    </el-card>

    <!-- 用户详情弹窗 -->
    <el-dialog v-model="detailVisible" title="用户信息" width="520px">
      <el-descriptions v-loading="detailLoading" :column="1" border>
        <el-descriptions-item label="用户名">{{ detail?.username }}</el-descriptions-item>
        <el-descriptions-item label="昵称">{{ detail?.nickname || '-' }}</el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ detail?.email || '-' }}</el-descriptions-item>
        <el-descriptions-item label="角色">
          <el-tag :type="detail?.role === 'ADMIN' ? 'danger' : 'info'">{{ detail?.roleText }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="detail?.status === 1 ? 'success' : 'info'">{{ detail?.statusText }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="注册时间">{{ detail?.createTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="任务总数">{{ detail?.total }}</el-descriptions-item>
        <el-descriptions-item label="已完成">{{ detail?.completed }}</el-descriptions-item>
        <el-descriptions-item label="完成率">
          <el-progress :percentage="detail?.completionRate ?? 0" :stroke-width="14" text-inside />
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button type="primary" @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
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

onMounted(getList)
</script>

<style scoped>
.pager {
  margin-top: 16px;
  justify-content: flex-end;
}
</style>
