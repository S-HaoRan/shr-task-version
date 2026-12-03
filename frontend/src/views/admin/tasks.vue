<template>
  <div class="page-container">
    <el-card shadow="never" class="toolbar">
      <el-form :inline="true" :model="query" @submit.prevent class="filter-form">
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="按标题搜索" :prefix-icon="Search" clearable
            style="width: 200px" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="用户">
          <el-select v-model="query.userId" placeholder="全部用户" clearable filterable style="width: 180px"
            @visible-change="handleUsersVisible">
            <el-option v-for="u in users" :key="u.userId" :label="`${u.nickname || u.username}(${u.username})`"
              :value="u.userId" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width: 130px">
            <el-option label="待处理" :value="0" />
            <el-option label="进行中" :value="1" />
            <el-option label="已完成" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="优先级">
          <el-select v-model="query.priority" placeholder="全部" clearable style="width: 130px">
            <el-option label="高" :value="1" />
            <el-option label="中" :value="2" />
            <el-option label="低" :value="3" />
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
            <div class="card-title">全站任务</div>
            <div class="card-title-desc">跨用户浏览所有任务，支持按截止日期与创建时间排序</div>
          </div>
        </div>
      </template>

      <el-table v-loading="loading" :data="list" stripe @sort-change="handleSortChange"
        class="admin-task-table">
        <el-table-column prop="username" label="所属用户" width="150">
          <template #default="{ row }">
            <div class="user-cell">
              <span class="avatar-mini">{{ (row.username || '?').slice(0, 1).toUpperCase() }}</span>
              <span class="user-cell-name">{{ row.username }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="标题" min-width="180" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="task-title">{{ row.title }}</span>
          </template>
        </el-table-column>
        <el-table-column label="优先级" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.priority === 1 ? 'danger' : row.priority === 2 ? 'warning' : 'info'"
              effect="light">
              {{ row.priorityText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'info' : row.status === 1 ? 'warning' : 'success'"
              effect="light">
              {{ row.statusText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="dueDate" label="截止日期" width="140" align="center" sortable="custom">
          <template #default="{ row }">
            <span :class="['due-text', { overdue: isOverdue(row) }]">
              {{ row.dueDate || '-' }}
              <el-tag v-if="isOverdue(row)" size="small" type="danger" effect="dark" round
                class="overdue-tag">逾期</el-tag>
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="text-muted">{{ row.description || '—' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" align="center" sortable="custom" />
        <template #empty>
          <el-empty description="没有匹配的任务" :image-size="80" />
        </template>
      </el-table>

      <el-pagination class="pager" background layout="total, sizes, prev, pager, next, jumper" :total="total"
        v-model:current-page="query.page" v-model:page-size="query.size" :page-sizes="[10, 20, 50]"
        @size-change="getList" @current-change="getList" />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted } from 'vue'
import { Search, Refresh } from '@element-plus/icons-vue'
import { listAllTasks, listUserStats, type AdminTaskQuery } from '@/api/admin'
import type { TaskVO } from '@/types'

const loading = ref(false)
const list = ref<TaskVO[]>([])
const total = ref(0)
const users = ref<any[]>([])

const query = reactive<AdminTaskQuery>({
  page: 1,
  size: 10,
  userId: undefined,
  status: undefined,
  priority: undefined,
  keyword: '',
  sortField: 'createTime',
  sortOrder: 'desc'
})

// 加载用户下拉（取前 100 个，演示数据足够）
// 管理员不产生任务，无需出现在按用户筛选的下拉里，过滤掉 ADMIN 角色
async function loadUsers() {
  const res = await listUserStats({ page: 1, size: 100 })
  users.value = res.records.filter((u) => u.role !== 'ADMIN')
}

// 下拉展开时重新拉取，保证新注册/变更的用户能及时出现
function handleUsersVisible(visible: boolean) {
  if (visible) loadUsers()
}

async function getList() {
  loading.value = true
  try {
    const res = await listAllTasks({
      page: query.page,
      size: query.size,
      userId: query.userId,
      status: query.status,
      priority: query.priority,
      keyword: query.keyword || undefined,
      sortField: query.sortField,
      sortOrder: query.sortOrder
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

// 表头排序：交由后端处理，仅允许 dueDate / createTime 两个字段
function handleSortChange({ prop, order }: { prop: string; order: string | null }) {
  if (order && (prop === 'dueDate' || prop === 'createTime')) {
    query.sortField = prop
    query.sortOrder = order === 'ascending' ? 'asc' : 'desc'
  } else {
    query.sortField = 'createTime'
    query.sortOrder = 'desc'
  }
  query.page = 1
  getList()
}

function handleReset() {
  query.userId = undefined
  query.status = undefined
  query.priority = undefined
  query.keyword = ''
  query.sortField = 'createTime'
  query.sortOrder = 'desc'
  query.page = 1
  getList()
}

// 未完成 + 截止日期早于今天 → 显示"逾期"标记
function isOverdue(row: TaskVO) {
  if (!row.dueDate || row.status === 2) return false
  return row.dueDate < new Date().toISOString().slice(0, 10)
}

onMounted(() => {
  loadUsers()
  getList()
})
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
  gap: 8px;
}

.avatar-mini {
  width: 26px;
  height: 26px;
  border-radius: 50%;
  background: linear-gradient(135deg, #4facfe 0%, #00c6a9 100%);
  color: #fff;
  font-weight: 600;
  font-size: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.user-cell-name {
  color: var(--text-1);
  font-weight: 500;
}

.task-title {
  font-weight: 500;
  color: var(--text-1);
}

.due-text {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.overdue {
  color: var(--danger);
  font-weight: 600;
}

.overdue-tag {
  height: 18px !important;
  line-height: 18px !important;
  padding: 0 6px !important;
  font-size: 11px !important;
}

.admin-task-table :deep(.el-table__row) {
  height: 48px;
}

.pager {
  margin-top: 16px;
  justify-content: flex-end;
}
</style>
