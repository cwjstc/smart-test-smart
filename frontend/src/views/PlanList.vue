<template>
  <div class="page">
    <el-card shadow="never" class="panel">
      <template #header>
        <div class="panel-header">
          <div class="title">测试计划</div>
          <el-button type="primary" @click="openPlanDialog()"
            >新建计划</el-button
          >
        </div>
      </template>

      <div class="filters">
        <el-tabs
          v-model="query.status"
          class="status-tabs"
          @tab-change="handleStatusChange"
        >
          <el-tab-pane name="">
            <template #label>
              <span class="status-tab-label">
                全部
                <span class="status-tab-count">{{ statusCounts.all }}</span>
              </span>
            </template>
          </el-tab-pane>
          <el-tab-pane name="未开始">
            <template #label>
              <span class="status-tab-label">
                未开始
                <span class="status-tab-count">{{ statusCounts.pending }}</span>
              </span>
            </template>
          </el-tab-pane>
          <el-tab-pane name="进行中">
            <template #label>
              <span class="status-tab-label">
                进行中
                <span class="status-tab-count">{{ statusCounts.running }}</span>
              </span>
            </template>
          </el-tab-pane>
          <el-tab-pane name="已完成">
            <template #label>
              <span class="status-tab-label">
                已完成
                <span class="status-tab-count">{{ statusCounts.done }}</span>
              </span>
            </template>
          </el-tab-pane>
        </el-tabs>
        <div class="filter-right">
          <el-input
            v-model="query.keyword"
            placeholder="可按计划名称搜索"
            clearable
            class="filter-item"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-button type="primary" @click="loadPlans">查询</el-button>
          <el-button @click="resetFilters">重置</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="filteredPlans" @row-click="goDetail">
        <el-table-column label="计划名称" min-width="220">
          <template #default="scope">
            <el-link type="primary" @click.stop="goDetail(scope.row)">
              {{ scope.row.name }}
            </el-link>
          </template>
        </el-table-column>
        <el-table-column prop="ownerName" label="负责人" width="120" />
        <el-table-column label="状态" width="100">
          <template #default="scope">
            <span :class="['plan-status', getPlanStatusClass(scope.row.status)]">
              {{ scope.row.status || '-' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="开始时间" width="180">
          <template #default="scope">
            {{ formatDateTime(scope.row.startTime) }}
          </template>
        </el-table-column>
        <el-table-column label="结束时间" width="180">
          <template #default="scope">
            {{ formatDateTime(scope.row.endTime) }}
          </template>
        </el-table-column>
        <el-table-column label="测试阶段" width="120">
          <template #default="scope">
            <span :class="['plan-phase', getPlanPhaseClass(scope.row.phase)]">
              {{ scope.row.phase || '-' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="project" label="关联项目" width="140" />
        <el-table-column label="通过率" width="140">
          <template #default="scope">
            <el-progress
              :percentage="Number(scope.row.passRate || 0)"
              :stroke-width="8"
            />
          </template>
        </el-table-column>
        <el-table-column label="结果分布" width="160">
          <template #default="scope">
            <div class="status-bar">
              <span
                class="status-seg pass"
                :style="{ width: `${calcRate(scope.row.stats, 'pass')}%` }"
              />
              <span
                class="status-seg fail"
                :style="{ width: `${calcRate(scope.row.stats, 'fail')}%` }"
              />
              <span
                class="status-seg blocked"
                :style="{ width: `${calcRate(scope.row.stats, 'blocked')}%` }"
              />
              <span
                class="status-seg untested"
                :style="{ width: `${calcRate(scope.row.stats, 'untested')}%` }"
              />
            </div>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="scope">
            <el-button link type="primary" @click.stop="goDetail(scope.row)"
              >详情</el-button
            >
            <el-button
              link
              type="primary"
              @click.stop="openPlanDialog(scope.row)"
              >编辑</el-button
            >
            <el-button link type="danger" @click.stop="handleDelete(scope.row)"
              >删除</el-button
            >
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          layout="total, prev, pager, next"
          :total="total"
          :page-size="query.size"
          :current-page="query.page"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <el-dialog
      v-model="planDialogVisible"
      width="520px"
      class="plan-dialog"
    >
      <template #header>
        <div class="plan-dialog-title">{{ planDialogTitle }}</div>
        <div class="plan-dialog-subtitle">填写计划信息</div>
      </template>
      <el-form label-width="90px" :model="planForm" class="plan-form">
        <el-form-item label="名称" required>
          <el-input v-model="planForm.name" />
        </el-form-item>
        <el-form-item label="负责人" required>
          <el-select v-model="planForm.ownerId" placeholder="请选择" filterable>
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
            <el-option
              v-for="user in users"
              :key="user.id"
              :label="user.name"
              :value="user.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" required>
          <el-select v-model="planForm.status" placeholder="请选择">
            <el-option
              v-for="item in statusOptions"
              :key="item"
              :label="item"
              :value="item"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="阶段">
          <el-select v-model="planForm.phase" placeholder="请选择" clearable>
            <el-option
              v-for="item in phaseOptions"
              :key="item"
              :label="item"
              :value="item"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="开始时间" required>
          <el-date-picker
            v-model="planForm.startTime"
            type="datetime"
            value-format="YYYY-MM-DDTHH:mm:ss"
            placeholder="选择开始时间"
          />
        </el-form-item>
        <el-form-item label="结束时间" required>
          <el-date-picker
            v-model="planForm.endTime"
            type="datetime"
            value-format="YYYY-MM-DDTHH:mm:ss"
            placeholder="选择结束时间"
          />
        </el-form-item>
        <el-form-item label="项目">
          <el-input v-model="planForm.project" placeholder="可填项目需求ID" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="plan-dialog-footer">
          <el-button @click="planDialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="saving" @click="submitPlan">
            保存
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import { useRouter } from "vue-router";
import {
  fetchPlans,
  createPlan,
  updatePlan,
  deletePlan,
  fetchUsers,
  fetchPlanStats,
} from "../api";
import { Search } from "@element-plus/icons-vue";

const router = useRouter();
const loading = ref(false);
const saving = ref(false);
const plans = ref([]);
const total = ref(0);
const users = ref([]);
const statusCounts = reactive({
  all: 0,
  pending: 0,
  running: 0,
  done: 0,
});

const query = reactive({
  page: 1,
  size: 13,
  status: "",
  ownerId: "",
  project: "",
  keyword: "",
});

const planDialogVisible = ref(false);
const planDialogTitle = ref("新建计划");
const editingId = ref(null);
const statusOptions = ["未开始", "进行中", "已完成"];
const phaseOptions = [
  "冒烟测试",
  "功能测试",
  "集成测试",
  "回归测试",
  "验证测试",
];
const planForm = reactive({
  name: "",
  ownerId: "",
  status: "",
  phase: "",
  startTime: "",
  endTime: "",
  project: "",
});

const resetForm = () => {
  planForm.name = "";
  planForm.ownerId = "";
  planForm.status = "";
  planForm.phase = "";
  planForm.startTime = "";
  planForm.endTime = "";
  planForm.project = "";
};

const formatDateTime = (value) => {
  if (!value) return "-";
  if (value.includes("T")) return value.replace("T", " ");
  return value;
};

const filteredPlans = computed(() => {
  let result = plans.value;
  if (query.keyword) {
    const keyword = query.keyword.trim().toLowerCase();
    if (keyword) {
      result = result.filter((item) =>
        (item.name || "").toLowerCase().includes(keyword)
      );
    }
  }
  if (query.ownerId) {
    result = result.filter(
      (item) => String(item.ownerId) === String(query.ownerId)
    );
  }
  if (query.project) {
    const keyword = query.project.trim().toLowerCase();
    if (keyword) {
      result = result.filter((item) =>
        (item.project || "").toLowerCase().includes(keyword)
      );
    }
  }
  return result;
});

const loadPlans = async () => {
  loading.value = true;
  try {
    const params = {
      page: query.page,
      size: query.size,
      status: query.status || undefined,
    };
    const data = await fetchPlans(params);
    plans.value = data.list || [];
    total.value = data.total || 0;
    loadStatusCounts();
    if (plans.value.length) {
      const results = await Promise.allSettled(
        plans.value.map((item) => fetchPlanStats(item.id))
      );
      results.forEach((result, index) => {
        if (result.status === "fulfilled") {
          const stats = result.value || {};
          plans.value[index].passRate = Number(stats.passRate || 0);
          plans.value[index].stats = stats;
        }
      });
    }
  } finally {
    loading.value = false;
  }
};

const loadStatusCounts = async () => {
  try {
    const [all, pending, running, done] = await Promise.all([
      fetchPlans({ page: 1, size: 1000 }),
      fetchPlans({ page: 1, size: 1000, status: "未开始" }),
      fetchPlans({ page: 1, size: 1000, status: "进行中" }),
      fetchPlans({ page: 1, size: 1000, status: "已完成" }),
    ]);
    statusCounts.all = all?.total ?? (all?.list || []).length;
    statusCounts.pending = pending?.total ?? (pending?.list || []).length;
    statusCounts.running = running?.total ?? (running?.list || []).length;
    statusCounts.done = done?.total ?? (done?.list || []).length;
  } catch {
    // keep previous counts on failure
  }
};

const calcRate = (stats, key) => {
  if (!stats || !stats.total) return 0;
  const value = Number(stats[key] || 0);
  return Math.round((value / stats.total) * 100);
};

const getPlanStatusClass = (value) => {
  if (value === "未开始") return "plan-status-pending";
  if (value === "进行中") return "plan-status-running";
  if (value === "已完成") return "plan-status-done";
  return "plan-status-default";
};

const getPlanPhaseClass = (value) => {
  if (value === "冒烟测试") return "plan-phase-smoke";
  if (value === "功能测试") return "plan-phase-feature";
  if (value === "集成测试") return "plan-phase-integration";
  if (value === "回归测试") return "plan-phase-regression";
  if (value === "验证测试") return "plan-phase-validation";
  return "plan-phase-default";
};

const handlePageChange = (page) => {
  query.page = page;
  loadPlans();
};

const resetFilters = () => {
  query.status = "";
  query.page = 1;
  query.ownerId = "";
  query.project = "";
  query.keyword = "";
  loadPlans();
};

const handleStatusChange = () => {
  query.page = 1;
  loadPlans();
};

const openPlanDialog = (row) => {
  resetForm();
  editingId.value = null;
  if (row && row.id) {
    planDialogTitle.value = "编辑计划";
    editingId.value = row.id;
    Object.assign(planForm, row);
  } else {
    planDialogTitle.value = "新建计划";
  }
  planDialogVisible.value = true;
};

const submitPlan = async () => {
  if (
    !planForm.name ||
    !planForm.ownerId ||
    !planForm.status ||
    !planForm.startTime ||
    !planForm.endTime
  ) {
    ElMessage.warning("请补齐必填信息");
    return;
  }
  if (
    planForm.startTime &&
    planForm.endTime &&
    planForm.startTime > planForm.endTime
  ) {
    ElMessage.warning("开始时间不能晚于结束时间");
    return;
  }
  saving.value = true;
  try {
    const payload = {
      name: planForm.name,
      ownerId: planForm.ownerId,
      status: planForm.status,
      phase: planForm.phase,
      startTime: planForm.startTime || undefined,
      endTime: planForm.endTime || undefined,
      project: planForm.project,
    };
    if (editingId.value) {
      await updatePlan(editingId.value, payload);
      ElMessage.success("更新成功");
    } else {
      await createPlan(payload);
      ElMessage.success("创建成功");
    }
    planDialogVisible.value = false;
    loadPlans();
  } finally {
    saving.value = false;
  }
};

const handleDelete = async (row) => {
  await ElMessageBox.confirm(`确认删除计划 ${row.name}？`, "提示", {
    type: "warning",
  });
  await deletePlan(row.id);
  ElMessage.success("删除成功");
  loadPlans();
};

const goDetail = (row) => {
  router.push(`/plans/${row.id}`);
};

onMounted(async () => {
  users.value = await fetchUsers({ includeDisabled: true });
  loadPlans();
});
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-height: calc(100vh - 112px);
}

.panel {
  border-radius: 12px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.title {
  font-weight: 600;
}

.filters {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 16px;
}

.filter-item {
  width: 160px;
}

.filter-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.status-tabs :deep(.el-tabs__nav-wrap::after) {
  display: none;
}

.status-tabs :deep(.el-tabs__item) {
  font-size: 14px;
  padding: 0 12px;
}

.pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: auto;
  padding-top: 16px;
}

.panel :deep(.el-table) {
  flex: 1;
}

.panel :deep(.el-card__body) {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.plan-status {
  display: inline-flex;
  align-items: center;
  padding: 2px 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 600;
  line-height: 1.4;
  border: 1px solid transparent;
  background: #f1f5f9;
  color: #64748b;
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
  display: inline-flex;
  align-items: center;
  padding: 2px 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 600;
  line-height: 1.4;
  border: 1px solid transparent;
  background: #f1f5f9;
  color: #64748b;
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

.status-bar {
  display: flex;
  width: 160px;
  height: 8px;
  border-radius: 999px;
  overflow: hidden;
  background: #eef2f7;
}

.status-seg {
  display: inline-block;
  height: 100%;
}

.status-seg.pass {
  background: #22c55e;
}

.status-seg.fail {
  background: #ef4444;
}

.status-seg.blocked {
  background: #f59e0b;
}

.status-seg.untested {
  background: #cbd5f5;
}

.status-tabs :deep(.el-tabs__header) {
  margin-bottom: 8px;
}

.status-tabs :deep(.el-tabs__nav-wrap) {
  min-height: 36px;
}

.status-tabs :deep(.el-tabs__item) {
  height: 32px;
  line-height: 32px;
  padding: 0 16px;
}

.status-tab-label {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-weight: 600;
}

.status-tab-count {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 18px;
  height: 18px;
  padding: 0 6px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 600;
  background: #eef2ff;
  color: #4338ca;
}

.plan-dialog-title {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
}

.plan-dialog-subtitle {
  font-size: 12px;
  color: #64748b;
  margin-top: 4px;
}

.plan-form {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.plan-dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

:deep(.plan-dialog .el-dialog) {
  border-radius: 16px;
  overflow: hidden;
  border: 1px solid #e6ebf2;
  box-shadow: 0 22px 40px rgba(15, 23, 42, 0.2);
}

:deep(.plan-dialog .el-dialog__header) {
  margin-right: 0;
  padding: 18px 22px 14px;
  background: linear-gradient(135deg, #f5f7ff 0%, #ffffff 60%);
  border-bottom: 1px solid #edf2f7;
}

:deep(.plan-dialog .el-dialog__body) {
  padding: 18px 22px 8px;
}

:deep(.plan-dialog .el-dialog__footer) {
  padding: 8px 22px 18px;
}

:deep(.plan-dialog .el-form-item__label) {
  color: #6b7280;
}

:deep(.plan-dialog .el-input__wrapper),
:deep(.plan-dialog .el-select__wrapper),
:deep(.plan-dialog .el-date-editor) {
  border-radius: 10px;
  background: #f8fafc;
}

:deep(.plan-dialog .el-button--primary) {
  background: linear-gradient(135deg, #4f46e5, #3b82f6);
  border: none;
  box-shadow: 0 10px 20px rgba(59, 130, 246, 0.24);
}

:deep(.plan-dialog .el-button--primary:hover) {
  background: linear-gradient(135deg, #4338ca, #2563eb);
}
</style>
