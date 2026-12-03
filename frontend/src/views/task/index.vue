<template>
  <div class="page-container">
    <!-- 顶部数据概览：3 张 KPI 小卡，让列表页看起来不那么单调 -->
    <el-row :gutter="16" class="kpi-row">
      <el-col :xs="24" :sm="8">
        <div class="kpi-card kpi-total">
          <div class="kpi-icon"><Tickets /></div>
          <div class="kpi-body">
            <div class="kpi-label">全部任务</div>
            <div class="kpi-value">{{ total }}</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="8">
        <div class="kpi-card kpi-progress">
          <div class="kpi-icon"><Loading /></div>
          <div class="kpi-body">
            <div class="kpi-label">当前页进行中</div>
            <div class="kpi-value">{{ statProcessing }}</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="8">
        <div class="kpi-card kpi-done">
          <div class="kpi-icon"><CircleCheck /></div>
          <div class="kpi-body">
            <div class="kpi-label">当前页已完成</div>
            <div class="kpi-value">{{ statDone }}</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 搜索/筛选区 -->
    <el-card shadow="never" class="toolbar">
      <el-form :inline="true" :model="query" @submit.prevent class="filter-form">
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="按标题搜索" :prefix-icon="Search" clearable
            style="width: 200px" @keyup.enter="handleSearch" />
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

    <!-- 操作 + 表格 -->
    <el-card shadow="never" class="table-card">
      <template #header>
        <div class="card-header">
          <div>
            <div class="card-title">任务列表</div>
            <div class="card-title-desc">按标题模糊搜索，支持截止日期与创建时间排序</div>
          </div>
          <el-button type="primary" :icon="Plus" @click="handleAdd">新建任务</el-button>
        </div>
      </template>

      <el-table v-loading="loading" :data="list" stripe @sort-change="handleSortChange"
        class="task-table" :header-cell-style="{ background: 'var(--surface-alt)' }">
        <el-table-column prop="title" label="标题" min-width="180" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="task-title">{{ row.title }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="priorityText" label="优先级" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="priorityTagType(row.priority)" disable-transitions effect="light">
              {{ row.priorityText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="statusText" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)" disable-transitions effect="light">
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
        <el-table-column label="操作" width="150" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" :icon="Edit" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" :icon="Delete" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="还没有任务，点击右上角新建第一条吧" :image-size="80">
            <el-button type="primary" :icon="Plus" @click="handleAdd">新建任务</el-button>
          </el-empty>
        </template>
      </el-table>

      <el-pagination class="pager" background
        layout="total, sizes, prev, pager, next, jumper" :total="total"
        v-model:current-page="query.page" v-model:page-size="query.size"
        :page-sizes="[5, 10, 20, 50]" @size-change="getList" @current-change="getList" />
    </el-card>

    <!-- 新建/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑任务' : '新建任务'" width="540px"
      @closed="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入任务标题" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" maxlength="2000" show-word-limit
            placeholder="请输入任务描述（选填）" />
        </el-form-item>
        <el-form-item label="截止日期" prop="dueDate">
          <el-date-picker v-model="form.dueDate" type="date" value-format="YYYY-MM-DD" placeholder="选择日期"
            style="width: 100%" />
        </el-form-item>
        <el-form-item label="优先级" prop="priority">
          <el-radio-group v-model="form.priority">
            <el-radio-button :value="1">高</el-radio-button>
            <el-radio-button :value="2">中</el-radio-button>
            <el-radio-button :value="3">低</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" style="width: 100%">
            <el-option label="待处理" :value="0" />
            <el-option label="进行中" :value="1" />
            <el-option label="已完成" :value="2" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, reactive, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import {
  Search, Refresh, Plus, Edit, Delete,
  Tickets, Loading, CircleCheck
} from '@element-plus/icons-vue'
import { listMyTasks, createTask, updateTask, deleteTask } from '@/api/task'
import type { TaskVO, TaskForm } from '@/types'

// 让 keep-alive 的 include: ['MyTasks'] 生效（<script setup> 需显式声明组件名）
defineOptions({ name: 'MyTasks' })

const loading = ref(false)
const list = ref<TaskVO[]>([])
const total = ref(0)

const query = reactive({
  page: 1,
  size: 10,
  status: undefined as number | undefined,
  priority: undefined as number | undefined,
  keyword: '',
  sortField: 'createTime' as 'createTime' | 'dueDate',
  sortOrder: 'desc' as 'asc' | 'desc'
})

// 当前页统计（演示用途，未拉全量避免额外接口）
const statProcessing = computed(() => list.value.filter(t => t.status === 1).length)
const statDone = computed(() => list.value.filter(t => t.status === 2).length)

// 列表查询
async function getList() {
  loading.value = true
  try {
    const res = await listMyTasks({
      page: query.page,
      size: query.size,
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
  query.status = undefined
  query.priority = undefined
  query.keyword = ''
  query.sortField = 'createTime'
  query.sortOrder = 'desc'
  query.page = 1
  getList()
}

// ---- 弹窗表单 ----
const dialogVisible = ref(false)
const isEdit = ref(false)
const editId = ref<number | null>(null)
const submitting = ref(false)
const formRef = ref<FormInstance>()
const form = reactive<TaskForm>({
  title: '',
  description: '',
  dueDate: '',
  priority: 2,
  status: 0
})

const rules: FormRules = {
  title: [
    { required: true, message: '请输入标题', trigger: 'blur' },
    { max: 100, message: '标题最长100个字符', trigger: 'blur' }
  ],
  priority: [{ required: true, message: '请选择优先级', trigger: 'change' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

function resetForm() {
  formRef.value?.resetFields()
  form.title = ''
  form.description = ''
  form.dueDate = ''
  form.priority = 2
  form.status = 0
  isEdit.value = false
  editId.value = null
}

function handleAdd() {
  resetForm()
  dialogVisible.value = true
}

function handleEdit(row: TaskVO) {
  isEdit.value = true
  editId.value = row.id
  form.title = row.title
  form.description = row.description || ''
  form.dueDate = row.dueDate || ''
  form.priority = row.priority
  form.status = row.status
  dialogVisible.value = true
}

async function submitForm() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      const payload: TaskForm = { ...form, description: form.description || undefined, dueDate: form.dueDate || undefined }
      if (isEdit.value && editId.value != null) {
        await updateTask(editId.value, payload)
        ElMessage.success('更新成功')
      } else {
        await createTask(payload)
        ElMessage.success('创建成功')
      }
      dialogVisible.value = false
      getList()
    } finally {
      submitting.value = false
    }
  })
}

async function handleDelete(row: TaskVO) {
  await ElMessageBox.confirm(`确定删除任务「${row.title}」吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
  await deleteTask(row.id)
  ElMessage.success('删除成功')
  // 删除后若当前页空了，回退一页
  if (list.value.length === 1 && query.page > 1) query.page--
  getList()
}

// ---- 展示辅助 ----
function priorityTagType(p: number) {
  return p === 1 ? 'danger' : p === 2 ? 'warning' : 'info'
}
function statusTagType(s: number) {
  return s === 0 ? 'info' : s === 1 ? 'warning' : 'success'
}
// 未完成且截止日期早于今天，标红提示
function isOverdue(row: TaskVO) {
  if (!row.dueDate || row.status === 2) return false
  return row.dueDate < new Date().toISOString().slice(0, 10)
}

onMounted(getList)
</script>

<style scoped>
/* KPI 卡片行 */
.kpi-row {
  margin-bottom: 4px;
}

.kpi-card {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 16px 18px;
  border-radius: var(--radius-lg);
  background: #fff;
  border: 1px solid var(--divider);
  box-shadow: var(--shadow-xs);
  transition: transform var(--dur-base) var(--ease-out),
    box-shadow var(--dur-base) var(--ease-out);
  height: 100%;
}

.kpi-card:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}

.kpi-icon {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  color: #fff;
  flex-shrink: 0;
}

.kpi-total .kpi-icon {
  background: linear-gradient(135deg, #4facfe, #3a8ee6);
  box-shadow: 0 4px 10px rgba(79, 172, 254, 0.35);
}

.kpi-progress .kpi-icon {
  background: linear-gradient(135deg, #fbbf24, #f59e0b);
  box-shadow: 0 4px 10px rgba(245, 158, 11, 0.32);
}

.kpi-done .kpi-icon {
  background: linear-gradient(135deg, #4ade80, #22c55e);
  box-shadow: 0 4px 10px rgba(34, 197, 94, 0.32);
}

.kpi-body {
  display: flex;
  flex-direction: column;
  line-height: 1.2;
  min-width: 0;
}

.kpi-label {
  font-size: 12px;
  color: var(--text-3);
}

.kpi-value {
  font-size: 22px;
  font-weight: 700;
  color: var(--text-1);
  margin-top: 4px;
}

/* 工具栏表单：小屏自动换行 */
.filter-form :deep(.el-form-item) {
  margin-bottom: 8px;
}

/* 表格卡片 header */
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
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

/* 表格更贴合内容 */
.task-table :deep(.el-table__row) {
  height: 48px;
}

.pager {
  margin-top: 16px;
  justify-content: flex-end;
}

@media (max-width: 768px) {
  .kpi-card {
    padding: 12px 14px;
  }
  .kpi-icon {
    width: 38px;
    height: 38px;
    font-size: 20px;
  }
  .kpi-value {
    font-size: 18px;
  }
  .card-header {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>
