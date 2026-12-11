<template>
  <div class="page">
    <div class="detail-layout">
      <el-card shadow="never" class="panel detail-panel" v-loading="loading">
      <template #header>
        <div class="panel-header">
          <div class="title">计划详情</div>
          <el-button type="primary" plain class="back-btn" @click="goBack">返回</el-button>
        </div>
      </template>
      <div class="detail-summary">
        <div class="summary-title summary-card">
          <div class="summary-label">计划名称</div>
          <div class="summary-name">{{ plan.name || '-' }}</div>
          <div class="summary-meta">
            <span :class="['summary-chip', 'plan-status', getPlanStatusClass(plan.status)]">
              {{ plan.status || '-' }}
            </span>
            <span :class="['summary-chip', 'plan-phase', getPlanPhaseClass(plan.phase)]">
              {{ plan.phase || '-' }}
            </span>
          </div>
        </div>
        <div class="summary-owners">
          <span class="summary-label">负责人</span>
          <span class="summary-value">{{ plan.ownerName || '-' }}</span>
        </div>
        <div class="summary-progress">
          <div class="summary-label">通过率</div>
          <el-progress
            :percentage="stats.passRate || 0"
            :stroke-width="8"
            status="success"
            :show-text="true"
          />
        </div>
        <div class="summary-time">
          <div class="summary-time-item">
            <div class="summary-label">开始时间</div>
            <div class="summary-value">{{ formatDateTime(plan.startTime) }}</div>
          </div>
          <div class="summary-time-item">
            <div class="summary-label">结束时间</div>
            <div class="summary-value">{{ formatDateTime(plan.endTime) }}</div>
          </div>
        </div>
        <div class="summary-project">
          <div class="summary-label">项目</div>
          <div class="summary-value">{{ plan.project || '-' }}</div>
        </div>
      </div>
      <el-divider />
      <div class="stats">
        <div class="stat-item stat-pass">
          <span class="stat-label">通过</span>
          <el-progress :percentage="getPercent(stats.pass)" :stroke-width="8" :show-text="false" />
        </div>
        <div class="stat-item stat-fail">
          <span class="stat-label">失败</span>
          <el-progress :percentage="getPercent(stats.fail)" :stroke-width="8" :show-text="false" />
        </div>
        <div class="stat-item stat-blocked">
          <span class="stat-label">阻塞</span>
          <el-progress :percentage="getPercent(stats.blocked)" :stroke-width="8" :show-text="false" />
        </div>
        <div class="stat-item stat-untested">
          <span class="stat-label">未测</span>
          <el-progress :percentage="getPercent(stats.untested)" :stroke-width="8" :show-text="false" />
        </div>
      </div>
      </el-card>

      <el-card shadow="never" class="panel plan-cases" v-loading="caseLoading">
      <template #header>
        <div class="panel-header">
          <div class="title">计划内用例</div>
          <div class="case-header-progress">
            <span class="case-progress-label">已测占比</span>
            <el-progress
              :percentage="testedPercent"
              :stroke-width="8"
              :show-text="false"
              class="case-progress-bar"
            />
            <span class="case-progress-value">{{ testedPercent }}%</span>
          </div>
          <div class="panel-actions">
            <el-select
              v-model="batchExecutorId"
              placeholder="批量执行人"
              clearable
              filterable
              empty-text="未搜索到相关人员"
            >
              <el-option v-for="user in users" :key="user.id" :label="user.name" :value="user.id" />
            </el-select>
            <el-select
              v-model="batchStatus"
              placeholder="批量状态"
              clearable
              :class="['status-select', getStatusClass(batchStatus)]"
            >
              <el-option label="通过" value="通过" class="status-option status-pass" />
              <el-option label="失败" value="失败" class="status-option status-fail" />
              <el-option label="阻塞" value="阻塞" class="status-option status-blocked" />
              <el-option label="未测" value="未测" class="status-option status-untested" />
            </el-select>
            <el-button @click="applyBatchUpdate">应用</el-button>
            <el-button type="danger" plain @click="removeSelectedCases">移除</el-button>
            <el-button type="primary" @click="openAddDialog">添加用例</el-button>
          </div>
        </div>
      </template>

      <el-table
        :data="pagedPlanCases"
        :empty-text="caseLoading ? ' ' : '暂无数据'"
        @row-click="handleRowClick"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="50" />
        <el-table-column prop="caseId" label="用例ID" width="100" />
        <el-table-column prop="caseTitle" label="用例标题" min-width="240" />
        <el-table-column label="执行人" width="180">
          <template #default="scope">
            <el-select
              v-model="scope.row.executorId"
              placeholder="选择执行人"
              filterable
              empty-text="未搜索到相关人员"
              @change="updateExecutor(scope.row)"
            >
              <el-option v-for="user in users" :key="user.id" :label="user.name" :value="user.id" />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="执行状态" width="160">
          <template #default="scope">
            <el-select
              v-model="scope.row.executeStatus"
              placeholder="执行状态"
              :class="['status-select', getStatusClass(scope.row.executeStatus)]"
              @change="updateStatus(scope.row)"
            >
              <el-option label="通过" value="通过" class="status-option status-pass" />
              <el-option label="失败" value="失败" class="status-option status-fail" />
              <el-option label="阻塞" value="阻塞" class="status-option status-blocked" />
              <el-option label="未测" value="未测" class="status-option status-untested" />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="90">
          <template #default="scope">
            <el-button link type="danger" @click="removeSingleCase(scope.row)">移除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination">
        <el-pagination
          layout="total, prev, pager, next"
          :total="planCasesTotal"
          :page-size="planCasePageSize"
          :current-page="planCasePage"
          @current-change="handlePlanCasePageChange"
        />
      </div>
      </el-card>
    </div>

    <el-dialog v-model="addDialogVisible" title="添加用例" width="760px" class="add-case-dialog">
      <el-form label-width="90px">
        <el-form-item label="目录" required>
          <el-tree-select
            v-model="selectedFolderId"
            :data="folderTree"
            :props="treeProps"
            node-key="id"
            check-strictly
            filterable
            placeholder="请选择目录"
            @change="loadAvailableCases"
          />
        </el-form-item>
        <el-form-item label="执行人">
          <el-select
            v-model="executorId"
            placeholder="请选择"
            filterable
            empty-text="未搜索到相关人员"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
            <el-option v-for="user in users" :key="user.id" :label="user.name" :value="user.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <el-table
        ref="availableTableRef"
        v-loading="availableLoading"
        :data="availableCases"
        :height="360"
        row-key="id"
        @selection-change="handleAvailableSelection"
      >
        <el-table-column type="selection" width="50" />
        <el-table-column prop="id" label="ID" width="90" />
        <el-table-column prop="title" label="用例标题" min-width="260" />
        <el-table-column prop="priority" label="优先级" width="100" />
        <el-table-column prop="type" label="类型" width="120" />
      </el-table>
      <template #footer>
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="adding" @click="submitAdd">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, ref } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  fetchPlanDetail,
  fetchPlanCases,
  fetchPlanStats,
  updatePlanCase,
  addPlanCases,
  removePlanCases,
  fetchUsers,
  fetchFolderTree,
  fetchCases
} from '../api'

const route = useRoute()
const router = useRouter()
const planId = Number(route.params.id)

const loading = ref(false)
const caseLoading = ref(false)
const adding = ref(false)
const availableLoading = ref(false)
const availableTableRef = ref(null)

const plan = ref({})
const stats = ref({})
const planCases = ref([])
const users = ref([])
const folderTree = ref([])
const availableCases = ref([])
const selectedCaseRows = ref([])
const selectedPlanCases = ref([])
const planCasePage = ref(1)
const planCasePageSize = ref(12)
const batchExecutorId = ref('')
const batchStatus = ref('')
const treeProps = { label: 'name', children: 'children' }

const addDialogVisible = ref(false)
const selectedFolderId = ref('')
const executorId = ref('')

const formatDateTime = (value) => {
  if (!value) return '-'
  if (value.includes('T')) return value.replace('T', ' ')
  return value
}

const planCasesTotal = computed(() => planCases.value.length)
const totalCount = computed(() => stats.value.total || 0)
const testedPercent = computed(() => getPercent(stats.value.tested))

const pagedPlanCases = computed(() => {
  const start = (planCasePage.value - 1) * planCasePageSize.value
  return planCases.value.slice(start, start + planCasePageSize.value)
})

const getPercent = (value) => {
  const total = totalCount.value
  if (!total) return 0
  return Math.min(100, Math.max(0, Math.round((value || 0) * 100 / total)))
}

const getStatusClass = (value) => {
  if (value === '通过') return 'status-pass'
  if (value === '失败') return 'status-fail'
  if (value === '阻塞') return 'status-blocked'
  if (value === '未测') return 'status-untested'
  return ''
}

const getPlanStatusClass = (value) => {
  if (value === '未开始') return 'plan-status-pending'
  if (value === '进行中') return 'plan-status-running'
  if (value === '已完成') return 'plan-status-done'
  return 'plan-status-default'
}

const getPlanPhaseClass = (value) => {
  if (value === '冒烟测试') return 'plan-phase-smoke'
  if (value === '功能测试') return 'plan-phase-feature'
  if (value === '集成测试') return 'plan-phase-integration'
  if (value === '回归测试') return 'plan-phase-regression'
  if (value === '验证测试') return 'plan-phase-validation'
  return 'plan-phase-default'
}

const loadPlan = async () => {
  const startAt = Date.now()
  loading.value = true
  try {
    plan.value = await fetchPlanDetail(planId)
  } finally {
    const elapsed = Date.now() - startAt
    const remain = 400 - elapsed
    if (remain > 0) {
      setTimeout(() => {
        loading.value = false
      }, remain)
    } else {
      loading.value = false
    }
  }
}

const loadCases = async () => {
  const startAt = Date.now()
  caseLoading.value = true
  try {
    planCases.value = []
    planCases.value = await fetchPlanCases(planId)
    planCasePage.value = 1
    await nextTick()
  } finally {
    const elapsed = Date.now() - startAt
    const remain = 400 - elapsed
    if (remain > 0) {
      setTimeout(() => {
        caseLoading.value = false
      }, remain)
    } else {
      caseLoading.value = false
    }
  }
}

const loadStats = async () => {
  stats.value = await fetchPlanStats(planId)
}

const loadInitial = async () => {
  const startAt = Date.now()
  loading.value = true
  caseLoading.value = true
  try {
    plan.value = {}
    stats.value = {}
    planCases.value = []
    const [usersRes, planRes, casesRes, statsRes] = await Promise.all([
      fetchUsers({ includeDisabled: true }),
      fetchPlanDetail(planId),
      fetchPlanCases(planId),
      fetchPlanStats(planId)
    ])
    users.value = usersRes || []
    plan.value = planRes || {}
    planCases.value = casesRes || []
    stats.value = statsRes || {}
    planCasePage.value = 1
    await nextTick()
  } finally {
    const elapsed = Date.now() - startAt
    const remain = 450 - elapsed
    if (remain > 0) {
      setTimeout(() => {
        loading.value = false
        caseLoading.value = false
      }, remain)
    } else {
      loading.value = false
      caseLoading.value = false
    }
  }
}

const loadFolders = async () => {
  folderTree.value = await fetchFolderTree()
}

const collectFolderIds = (node) => {
  const ids = []
  const walk = (item) => {
    ids.push(item.id)
    if (item.children && item.children.length) {
      item.children.forEach(walk)
    }
  }
  if (node) walk(node)
  return ids
}

const findFolderNode = (nodes, id) => {
  for (const node of nodes) {
    if (node.id === id) return node
    if (node.children && node.children.length) {
      const match = findFolderNode(node.children, id)
      if (match) return match
    }
  }
  return null
}

const loadAvailableCases = async () => {
  if (!selectedFolderId.value) {
    availableCases.value = []
    return
  }
  const folderNode = findFolderNode(folderTree.value, selectedFolderId.value)
  const folderIds = collectFolderIds(folderNode)
  availableLoading.value = true
  try {
    const requests = folderIds.map((id) =>
      fetchCases({
        page: 1,
        size: 1000,
        folderId: id
      })
    )
    const results = await Promise.all(requests)
    const merged = new Map()
    results.forEach((res) => {
      ;(res.list || []).forEach((item) => {
        merged.set(item.id, item)
      })
    })
    availableCases.value = Array.from(merged.values())
  } finally {
    availableLoading.value = false
  }
}

const handleAvailableSelection = (rows) => {
  selectedCaseRows.value = rows
}

const updateExecutor = async (row) => {
  await updatePlanCase(planId, row.caseId, { executorId: row.executorId })
  ElMessage.success('执行人已更新')
}

const updateStatus = async (row) => {
  await updatePlanCase(planId, row.caseId, { executeStatus: row.executeStatus })
  ElMessage.success('状态已更新')
  loadStats()
}

const handleSelectionChange = (rows) => {
  selectedPlanCases.value = rows
}

const handleRowClick = (row, column, event) => {
  const target = event?.target
  if (target && (target.closest('.el-select') || target.closest('.el-checkbox') || target.closest('.el-button'))) {
    return
  }
  if (row && row.caseId) {
    router.push(`/cases/${row.caseId}`)
  }
}

const hasSelection = computed(() => selectedPlanCases.value.length > 0)

const handlePlanCasePageChange = (page) => {
  planCasePage.value = page
  selectedPlanCases.value = []
}

const applyBatchUpdate = async () => {
  if (!hasSelection.value) {
    ElMessage.warning('请先选择用例')
    return
  }
  if (!batchExecutorId.value && !batchStatus.value) {
    ElMessage.warning('请选择执行人或状态')
    return
  }
  const payload = {}
  if (batchExecutorId.value) payload.executorId = batchExecutorId.value
  if (batchStatus.value) payload.executeStatus = batchStatus.value
  await Promise.all(
    selectedPlanCases.value.map((item) =>
      updatePlanCase(planId, item.caseId, payload)
    )
  )
  ElMessage.success('批量更新成功')
  batchExecutorId.value = ''
  batchStatus.value = ''
  loadCases()
  loadStats()
}

const removeCasesByIds = async (caseIds, remainingOnPage) => {
  if (!caseIds.length) return
  const shouldAdjustPage = typeof remainingOnPage === 'number' && remainingOnPage <= 0
  await ElMessageBox.confirm('确认从计划中移除所选用例？', '提示', { type: 'warning' })
  await removePlanCases(planId, { caseIds })
  ElMessage.success('移除成功')
  selectedPlanCases.value = []
  if (shouldAdjustPage) {
    const remaining = Math.max(0, planCases.value.length - caseIds.length)
    const maxPage = Math.max(1, Math.ceil(remaining / planCasePageSize.value))
    if (planCasePage.value > maxPage) {
      planCasePage.value = maxPage
    }
  }
  loadCases()
  loadStats()
}

const removeSelectedCases = async () => {
  if (!hasSelection.value) {
    ElMessage.warning('请先选择用例')
    return
  }
  const ids = selectedPlanCases.value.map((item) => item.caseId)
  const remainingOnPage = pagedPlanCases.value.length - selectedPlanCases.value.length
  removeCasesByIds(ids, remainingOnPage)
}

const removeSingleCase = async (row) => {
  if (!row?.caseId) return
  const remainingOnPage = pagedPlanCases.value.length - 1
  removeCasesByIds([row.caseId], remainingOnPage)
}

const openAddDialog = () => {
  selectedFolderId.value = ''
  executorId.value = ''
  availableCases.value = []
  selectedCaseRows.value = []
  addDialogVisible.value = true
  loadFolders()
}

const submitAdd = async () => {
  const existingIds = new Set(planCases.value.map((item) => item.caseId))
  const duplicatedRows = selectedCaseRows.value.filter((item) => existingIds.has(item.id))
  if (duplicatedRows.length) {
    const keepRows = selectedCaseRows.value.filter((item) => !existingIds.has(item.id))
    selectedCaseRows.value = keepRows
    await nextTick()
    const table = availableTableRef.value
    if (table) {
      table.clearSelection()
      keepRows.forEach((row) => {
        table.toggleRowSelection(row, true)
      })
    }
    ElMessage.warning(`已删除计划中已添加用例 ${duplicatedRows.length} 条`)
  }
  const ids = selectedCaseRows.value.map((item) => item.id)
  if (!ids.length) {
    ElMessage.warning('请选择要添加的用例')
    return
  }
  adding.value = true
  try {
    await addPlanCases(planId, {
      caseIds: ids,
      executorId: executorId.value || undefined
    })
    ElMessage.success('添加成功')
    addDialogVisible.value = false
    loadCases()
    loadStats()
  } finally {
    adding.value = false
  }
}

const goBack = () => {
  const from = route.query.from
  if (route.query.source === 'notify') {
    sessionStorage.removeItem('notifyBaseFrom')
  }
  if (typeof from === 'string' && from) {
    router.push(from)
    return
  }
  router.back()
}


onMounted(async () => {
  loadInitial()
})
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  gap: 16px;
  height: calc(100vh - 112px);
  overflow: hidden;
}

.detail-layout {
  display: flex;
  gap: 16px;
  flex: 1;
  min-height: 0;
}

.detail-panel {
  width: 360px;
  flex-shrink: 0;
}

.panel {
  border-radius: 12px;
}

.panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.case-header-progress {
  display: flex;
  align-items: center;
  gap: 10px;
  flex: 1;
  min-width: 220px;
  max-width: 420px;
  margin: 0 16px;
}

.case-progress-label {
  font-size: 12px;
  color: #8c95a5;
  white-space: nowrap;
}

.case-progress-bar {
  flex: 1;
  min-width: 180px;
}

.case-progress-value {
  font-size: 12px;
  color: #6b7280;
  min-width: 36px;
  text-align: right;
}

.status-option {
  font-weight: 600;
}

.status-pass {
  color: #22c55e;
}

.status-fail {
  color: #ef4444;
}

.status-blocked {
  color: #f59e0b;
}

.status-untested {
  color: #94a3b8;
}

.status-select.status-pass :deep(.el-select__selected-item) {
  color: #22c55e;
  font-weight: 600;
}

.status-select.status-fail :deep(.el-select__selected-item) {
  color: #ef4444;
  font-weight: 600;
}

.status-select.status-blocked :deep(.el-select__selected-item) {
  color: #f59e0b;
  font-weight: 600;
}

.status-select.status-untested :deep(.el-select__selected-item) {
  color: #94a3b8;
  font-weight: 600;
}

.title {
  font-weight: 600;
}

.panel-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.stats {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
}

.stat-item {
  padding: 8px 12px;
  background: #f8f9fb;
  border-radius: 8px;
  min-width: 120px;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.stat-label {
  font-weight: 600;
}

.detail-summary {
  display: flex;
  flex-direction: column;
  gap: 12px;
  min-height: 260px;
}

.summary-title {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.summary-name {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
}

.summary-meta {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.summary-chip {
  padding: 4px 10px;
  background: #f3f6fb;
  border-radius: 999px;
  font-size: 12px;
  color: #4b5563;
}

.plan-status {
  border: 1px solid transparent;
  font-weight: 600;
}

.plan-status-pending {
  background: #f8fafc;
  border-color: #e2e8f0;
  color: #64748b;
}

.plan-status-running {
  background: #eff6ff;
  border-color: #bfdbfe;
  color: #2563eb;
}

.plan-status-done {
  background: #ecfdf3;
  border-color: #86efac;
  color: #16a34a;
}

.plan-status-default {
  background: #f1f5f9;
  border-color: #e2e8f0;
  color: #64748b;
}

.plan-phase {
  border: 1px solid transparent;
  font-weight: 600;
}

.plan-phase-smoke {
  background: #fff7ed;
  border-color: #fdba74;
  color: #c2410c;
}

.plan-phase-feature {
  background: #eff6ff;
  border-color: #bfdbfe;
  color: #2563eb;
}

.plan-phase-integration {
  background: #eef2ff;
  border-color: #c7d2fe;
  color: #4338ca;
}

.plan-phase-regression {
  background: #ecfdf3;
  border-color: #86efac;
  color: #16a34a;
}

.plan-phase-validation {
  background: #fef3c7;
  border-color: #fcd34d;
  color: #b45309;
}

.plan-phase-default {
  background: #f1f5f9;
  border-color: #e2e8f0;
  color: #64748b;
}

.summary-card,
.summary-owners,
.summary-time-item,
.summary-project {
  padding: 8px 10px;
  border-radius: 8px;
  background: #f8f9fb;
  min-height: 64px;
}

.summary-owners {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.summary-time-item {
  min-height: 72px;
}

.summary-card {
  min-height: 110px;
}

.summary-progress {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding-left: 4px;
}

.summary-time {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.summary-label {
  font-size: 12px;
  color: #8c95a5;
  margin-bottom: 4px;
}

.summary-value {
  font-size: 13px;
  color: #1f2937;
  word-break: break-word;
}


.stat-pass {
  background: #e7f8ef;
  color: #22c55e;
  font-weight: 600;
}

.stat-fail {
  background: #feecec;
  color: #ef4444;
  font-weight: 600;
}

.stat-blocked {
  background: #fff5e6;
  color: #f59e0b;
  font-weight: 600;
}

.stat-untested {
  background: #eef2f7;
  color: #94a3b8;
  font-weight: 600;
}

.back-btn {
  min-width: 88px;
  height: 34px;
  padding: 0 18px;
  font-weight: 600;
}

.stat-total {
  background: #edf2ff;
  color: #4c6ef5;
  font-weight: 600;
}

.stat-tested {
  background: #eafaf8;
  color: #14b8a6;
  font-weight: 600;
}

.plan-cases {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-height: 0;
  background: #ffffff;
}

.plan-cases :deep(.el-card__body) {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-height: 0;
}

.plan-cases :deep(.el-table) {
  flex: 1;
  height: 100%;
  min-height: 560px;
}

.plan-cases :deep(.el-table__inner-wrapper) {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.plan-cases :deep(.el-table__body-wrapper) {
  flex: 1;
  overflow: hidden;
  background: #ffffff;
  min-height: 520px;
}

.plan-cases :deep(.el-table__empty-block) {
  min-height: 100%;
  background: #ffffff;
}

.pagination {
  display: flex;
  justify-content: flex-end;
  padding-top: 12px;
  margin-top: auto;
}


@media (max-width: 1200px) {
  .detail-layout {
    flex-direction: column;
  }

  .detail-panel {
    width: 100%;
  }

  .plan-cases :deep(.el-table) {
    min-height: 420px;
  }

  .plan-cases :deep(.el-table__body-wrapper) {
    min-height: 380px;
  }
}

</style>

