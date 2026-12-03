<template>
  <div class="page-container">
    <el-card shadow="never" class="toolbar">
      <el-form :inline="true" :model="query" @submit.prevent>
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="按标题搜索" clearable style="width: 180px"
            @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="用户">
          <el-select v-model="query.userId" placeholder="全部用户" clearable filterable style="width: 160px">
            <el-option v-for="u in users" :key="u.userId" :label="`${u.nickname || u.username}(${u.username})`"
              :value="u.userId" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width: 120px">
            <el-option label="待处理" :value="0" />
            <el-option label="进行中" :value="1" />
            <el-option label="已完成" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="list" border stripe @sort-change="handleSortChange">
        <el-table-column prop="username" label="所属用户" width="130" />
        <el-table-column prop="title" label="标题" min-width="160" show-overflow-tooltip />
        <el-table-column label="优先级" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.priority === 1 ? 'danger' : row.priority === 2 ? 'warning' : 'info'">
              {{ row.priorityText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'info' : row.status === 1 ? 'warning' : 'success'">
              {{ row.statusText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="dueDate" label="截止日期" width="120" align="center" sortable="custom">
          <template #default="{ row }">{{ row.dueDate || '-' }}</template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="180" show-overflow-tooltip />
        <el-table-column prop="createTime" label="创建时间" width="160" align="center" sortable="custom" />
      </el-table>

      <el-pagination class="pager" background layout="total, sizes, prev, pager, next" :total="total"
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

const query = reactive<AdminTaskQuery>({ page: 1, size: 10, userId: undefined, status: undefined, keyword: '', sortField: 'createTime', sortOrder: 'desc' })

// 加载用户下拉（取前 100 个，演示数据足够）
async function loadUsers() {
  const res = await listUserStats({ page: 1, size: 100 })
  users.value = res.records
}

async function getList() {
  loading.value = true
  try {
    const res = await listAllTasks({
      page: query.page,
      size: query.size,
      userId: query.userId,
      status: query.status,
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
  query.keyword = ''
  query.sortField = 'createTime'
  query.sortOrder = 'desc'
  query.page = 1
  getList()
}

onMounted(() => {
  loadUsers()
  getList()
})
</script>

<style scoped>
.pager {
  margin-top: 16px;
  justify-content: flex-end;
}
</style>
