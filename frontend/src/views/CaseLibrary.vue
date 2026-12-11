<template>
  <div class="page">
    <div class="case-layout">
      <div class="case-tree">
        <div class="panel-header compact">
          <div class="panel-title">功能模块</div>
          <div class="panel-actions">
            <el-tooltip content="新建目录" placement="top">
              <el-button type="primary" circle size="small" @click="openFolderDialog">
                <el-icon><Plus /></el-icon>
              </el-button>
            </el-tooltip>
            <el-tooltip content="编辑目录" placement="top">
            <el-button
              circle
              size="small"
              :disabled="!selectedFolder || isAllModulesSelected"
              @click="openEditFolderDialog"
            >
              <el-icon><Edit /></el-icon>
            </el-button>
            </el-tooltip>
            <el-tooltip content="删除目录" placement="top">
              <el-button
                circle
                size="small"
                type="danger"
              :disabled="!selectedFolder || isAllModulesSelected"
              @click="handleDeleteFolder"
            >
              <el-icon><DeleteIcon /></el-icon>
            </el-button>
            </el-tooltip>
          </div>
        </div>
        <el-skeleton v-if="treeLoading" :rows="6" animated />
        <el-tree
          v-else
          :data="folderTree"
          :props="treeProps"
          node-key="id"
          default-expand-all
          highlight-current
          @node-click="handleFolderClick"
        />
      </div>
      <div class="case-table">
        <div class="panel-header">
          <div class="panel-title">{{ currentFolderTitle }}</div>
          <div class="panel-actions action-bar">
            <el-button type="primary" @click="openCaseDialog()">新建用例</el-button>
            <el-dropdown split-button type="primary" class="action-split action-import" @click="openImportPreview">
              <el-icon><Upload /></el-icon>
              导入用例
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="openImportPreviewCurrentFolder">
                    <img class="import-icon" src="/excel-icon.png" alt="Excel" />
                    导入到当前目录.xlsx
                  </el-dropdown-item>
                  <el-dropdown-item @click="openImportPreview">
                    <img class="import-icon" src="/excel-icon.png" alt="Excel" />
                    导入到根目录.xlsx
                  </el-dropdown-item>
                  <el-dropdown-item @click="openXmindImportCurrentFolder">
                    <img class="import-icon" src="/xmind-icon.webp" alt="XMind" />
                    导入到当前目录.xmind
                  </el-dropdown-item>
                  <el-dropdown-item @click="openXmindImportRoot">
                    <img class="import-icon" src="/xmind-icon.webp" alt="XMind" />
                    导入到根目录.xmind
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
            <el-dropdown split-button class="action-split action-export" @click="triggerExport">
              <el-icon><Download /></el-icon>
              导出用例
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="triggerExportCurrentFolder">
                    <img class="import-icon" src="/excel-icon.png" alt="Excel" />
                    导出当前目录.xlsx
                  </el-dropdown-item>
                  <el-dropdown-item @click="triggerExport">
                    <img class="import-icon" src="/excel-icon.png" alt="Excel" />
                    导出全部目录.xlsx
                  </el-dropdown-item>
                  <el-dropdown-item @click="exportXmindCurrentFolder">
                    <img class="import-icon" src="/xmind-icon.webp" alt="XMind" />
                    导出当前目录.xmind
                  </el-dropdown-item>
                  <el-dropdown-item @click="exportXmindAll">
                    <img class="import-icon" src="/xmind-icon.webp" alt="XMind" />
                    导出全部目录.xmind
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
        <div class="header-divider" />

        <div class="toolbar-row">
          <div class="batch-actions">
            <el-button class="batch-btn is-link-plan" size="small" @click="openLinkPlanDialog">
              <el-icon><Link /></el-icon>
              关联计划
            </el-button>
            <el-button class="batch-btn" size="small" @click="openBatchMove">
              <el-icon><Rank /></el-icon>
              批量移动
            </el-button>
            <el-button class="batch-btn is-danger" size="small" @click="handleBatchDelete">
              <el-icon><DeleteIcon /></el-icon>
              批量删除
            </el-button>
          </div>
          <div class="filters">
            <div class="filter-right">
              <div class="sort-group">
                <el-select
                  v-model="query.sortField"
                  class="sort-select"
                  @change="handleSortFieldChange"
                >
                  <el-option label="更新时间" value="updatedTime" />
                  <el-option label="优先级" value="priority" />
                </el-select>
                <el-button
                  class="sort-toggle"
                  :type="query.sortOrder === 'asc' ? 'primary' : 'default'"
                  @click="toggleSortOrder"
                >
                  <el-icon>
                    <CaretTop v-if="query.sortOrder === 'asc'" />
                    <CaretBottom v-else />
                  </el-icon>
                </el-button>
              </div>
              <el-input v-model="query.keyword" placeholder="搜索标题" clearable class="filter-item" />
              <el-select v-model="query.priority" placeholder="优先级" clearable class="filter-item">
                <el-option label="P0" value="P0" />
                <el-option label="P1" value="P1" />
                <el-option label="P2" value="P2" />
                <el-option label="P3" value="P3" />
              </el-select>
              <el-select v-model="query.type" placeholder="类型" clearable class="filter-item">
                <el-option v-for="item in typeOptions" :key="item" :label="item" :value="item" />
              </el-select>
              <el-select
                v-model="query.ownerId"
                placeholder="负责人"
                clearable
                filterable
                empty-text="未搜索到相关人员"
                class="filter-item"
              >
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
                <el-option v-for="user in users" :key="user.id" :label="user.name" :value="user.id" />
              </el-select>
              <el-button type="primary" @click="loadCases">查询</el-button>
              <el-button @click="resetFilters">重置</el-button>
            </div>
          </div>
        </div>
        <div class="toolbar-divider" />

        <div class="case-list">
          <el-table
            ref="tableRef"
            :data="cases"
            @selection-change="handleSelectionChange"
            @row-click="handleRowClick"
          >
            <el-table-column type="selection" width="50" />
            <el-table-column prop="id" label="ID" width="90" />
            <el-table-column label="用例标题" min-width="240">
              <template #default="scope">
                <el-tooltip
                  v-if="(scope.row.title || '').length > 60"
                  :content="scope.row.title"
                  placement="top"
                  popper-class="rect-tooltip"
                  effect="light"
                >
                  <el-link type="primary" class="title-ellipsis" @click.stop="goDetail(scope.row)">
                    {{ scope.row.title }}
                  </el-link>
                </el-tooltip>
                <el-link v-else type="primary" class="title-ellipsis" @click.stop="goDetail(scope.row)">
                  {{ scope.row.title }}
                </el-link>
              </template>
            </el-table-column>
            <el-table-column label="优先级" width="90">
              <template #default="scope">
                <el-tag :class="`priority-tag priority-${(scope.row.priority || '').toLowerCase()}`">
                  {{ scope.row.priority || '-' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="类型" width="120">
              <template #default="scope">
                <span :class="['case-type', getCaseTypeClass(scope.row.type)]">
                  {{ scope.row.type || '-' }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="ownerName" label="负责人" width="120" />
            <el-table-column label="更新时间" width="170">
              <template #default="scope">
                {{ formatDateTime(scope.row.updatedTime) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="220">
              <template #default="scope">
                <el-button link class="action-detail" @click.stop="goDetail(scope.row)">详情</el-button>
                <el-button link type="primary" @click.stop="openCaseDialog(scope.row)">编辑</el-button>
                <el-button link type="danger" @click.stop="handleDelete(scope.row)">删除</el-button>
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
        </div>
      </div>
    </div>

    <el-dialog v-model="caseDialogVisible" width="640px" class="case-dialog">
      <template #header>
        <div class="case-dialog-title">{{ caseDialogTitle }}</div>
        <div class="case-dialog-subtitle">填写用例信息</div>
      </template>
      <el-form :model="caseForm" label-width="120px" class="case-form">
        <div class="form-section">
          <div class="form-section-title">基础信息</div>
          <el-form-item label="标题" required>
            <el-input v-model="caseForm.title" />
          </el-form-item>
          <el-form-item label="优先级" required>
            <el-select v-model="caseForm.priority" placeholder="请选择">
              <el-option label="P0" value="P0" />
              <el-option label="P1" value="P1" />
              <el-option label="P2" value="P2" />
              <el-option label="P3" value="P3" />
            </el-select>
          </el-form-item>
          <el-form-item label="类型" required>
            <el-select v-model="caseForm.type" placeholder="请选择">
              <el-option v-for="item in typeOptions" :key="item" :label="item" :value="item" />
            </el-select>
          </el-form-item>
          <el-form-item label="目录（模块）" required>
            <el-tree-select
              v-model="caseForm.folderId"
              :data="folderTree"
              :props="treeProps"
              node-key="id"
              check-strictly
              filterable
              placeholder="请选择目录"
            />
          </el-form-item>
          <el-form-item label="负责人" required>
            <el-select
              v-model="caseForm.ownerId"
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
        </div>
        <div class="form-divider" />
        <div class="form-section">
          <div class="form-section-title">详细描述</div>
          <el-form-item label="前置条件">
            <el-input v-model="caseForm.precondition" type="textarea" rows="2" />
          </el-form-item>
          <el-form-item label="步骤">
            <el-input v-model="caseForm.steps" type="textarea" rows="2" />
          </el-form-item>
          <el-form-item label="预期结果">
            <el-input v-model="caseForm.expectedResult" type="textarea" rows="2" />
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <div class="case-dialog-footer">
          <el-button @click="caseDialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="saving" @click="submitCase">保存</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="moveDialogVisible" width="480px" class="panel-dialog">
      <template #header>
        <div class="panel-dialog-title">批量移动</div>
        <div class="panel-dialog-subtitle">选择目标目录</div>
      </template>
      <el-form label-width="90px" class="panel-form">
        <el-form-item label="目标目录" required>
          <el-tree-select
            v-model="moveFolderId"
            :data="folderTree"
            :props="treeProps"
            node-key="id"
            check-strictly
            filterable
            placeholder="请选择目录"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="panel-dialog-footer">
          <el-button @click="moveDialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="moving" @click="submitBatchMove">确认</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="folderDialogVisible" width="420px" class="folder-dialog">
      <template #header>
        <div class="folder-dialog-title">新建目录</div>
        <div class="folder-dialog-subtitle">创建并归类用例目录</div>
      </template>
      <el-form label-width="90px" class="folder-form">
        <el-form-item label="目录名称" required>
          <el-input v-model="folderForm.name" placeholder="请输入目录名称" />
        </el-form-item>
        <el-form-item label="父目录">
          <el-tree-select
            v-model="folderForm.parentId"
            :data="folderTree"
            :props="treeProps"
            node-key="id"
            check-strictly
            filterable
            placeholder="默认根目录"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="folder-dialog-footer">
          <el-button @click="folderDialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="savingFolder" @click="submitFolder">保存</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="editFolderDialogVisible" width="420px" class="folder-dialog">
      <template #header>
        <div class="folder-dialog-title">编辑目录</div>
        <div class="folder-dialog-subtitle">更新目录信息</div>
      </template>
      <el-form label-width="90px" class="folder-form">
        <el-form-item label="目录名称" required>
          <el-input v-model="editFolderForm.name" placeholder="请输入目录名称" />
        </el-form-item>
        <el-form-item label="父目录">
          <el-tree-select
            v-model="editFolderForm.parentId"
            :data="folderTree"
            :props="treeProps"
            node-key="id"
            check-strictly
            filterable
            clearable
            placeholder="默认根目录"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="folder-dialog-footer">
          <el-button @click="editFolderDialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="savingFolder" @click="submitEditFolder">保存</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="linkPlanDialogVisible" width="560px" class="panel-dialog">
      <template #header>
        <div class="panel-dialog-title">关联测试计划</div>
        <div class="panel-dialog-subtitle">选择要关联的计划</div>
      </template>
      <el-form label-width="100px" class="panel-form">
        <el-form-item label="关联方式" required>
          <el-radio-group v-model="linkPlanMode">
            <el-radio label="existing">选择已有计划</el-radio>
            <el-radio label="new">新建计划</el-radio>
          </el-radio-group>
        </el-form-item>
        <template v-if="linkPlanMode === 'existing'">
          <el-form-item label="测试计划" required>
            <el-select
              v-model="selectedPlanId"
              placeholder="请选择测试计划"
              filterable
              :loading="planLoading"
            >
              <el-option
                v-for="plan in planOptions"
                :key="plan.id"
                :label="formatPlanLabel(plan)"
                :value="plan.id"
              />
            </el-select>
          </el-form-item>
        </template>
        <template v-else>
          <el-form-item label="计划名称" required>
            <el-input v-model="planForm.name" />
          </el-form-item>
          <el-form-item label="负责人" required>
            <el-select
              v-model="planForm.ownerId"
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
        </template>
      </el-form>
      <template #footer>
        <div class="panel-dialog-footer">
          <el-button @click="linkPlanDialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="linking" @click="submitLinkPlan">确认</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="importPreviewVisible" width="560px" class="panel-dialog">
      <template #header>
        <div class="panel-dialog-title">{{ importPreviewTitle }}</div>
        <div class="panel-dialog-subtitle">确认导入目录与模板格式</div>
      </template>
      <div class="import-preview">
        <div class="preview-title">表头要求</div>
        <div class="preview-desc">请确保 Excel 第一行包含以下字段（顺序必须一致）：</div>
        <div class="preview-table">
          <div class="preview-row">
            <span class="preview-cell">模块</span>
            <span class="preview-cell">用例标题</span>
            <span class="preview-cell">优先级</span>
            <span class="preview-cell">类型</span>
          </div>
          <div class="preview-row">
            <span class="preview-cell">前置条件</span>
            <span class="preview-cell">测试步骤</span>
            <span class="preview-cell">预期结果</span>
          </div>
        </div>
        <div class="preview-tip">
          示例：模块路径为 “A/B/C”
          <el-link class="preview-link" type="primary" :href="importTemplateHref" target="_blank">下载模板</el-link>
        </div>
      </div>
      <template #footer>
        <div class="panel-dialog-footer">
          <el-button @click="importPreviewVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmImport">选择文件导入</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="xmindPreviewVisible" width="560px" class="panel-dialog">
      <template #header>
        <div class="panel-dialog-title">{{ xmindPreviewTitle }}</div>
        <div class="panel-dialog-subtitle">确认导入目录与文件格式</div>
      </template>
      <div class="import-preview">
        <div class="preview-block">
          <div class="preview-title">XMind 导入规则</div>
          <div class="preview-item">目录节点：作为模块路径</div>
          <div class="preview-item">用例节点：以“TC: 标题”标识</div>
          <div class="preview-item">子节点字段：CO 前置条件 / ST 测试步骤 / EX 预期结果</div>
          <div class="preview-item">优先级：1~4 -> P0~P3（后端解析）</div>
        </div>
        <div class="preview-block">
          <div class="preview-title">导入位置</div>
          <div class="preview-item">{{ xmindPreviewFolderText }}</div>
        </div>
        <div class="preview-block">
          <div class="preview-title">示例图</div>
          <img
            class="xmind-preview-image"
            :src="xmindPreviewImage"
            alt="XMind 导入示例"
          />
        </div>
      </div>
      <template #footer>
        <div class="panel-dialog-footer">
          <el-button @click="xmindPreviewVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmXmindImport">选择文件导入</el-button>
        </div>
      </template>
    </el-dialog>

    <el-upload
      ref="uploadRef"
      class="hidden-upload"
      :auto-upload="false"
      :show-file-list="false"
      accept=".xlsx,.xls"
      :on-change="handleImport"
    >
      <el-button class="hidden-trigger">上传</el-button>
    </el-upload>

    <el-upload
      ref="xmindUploadRef"
      class="hidden-upload"
      :auto-upload="false"
      :show-file-list="false"
      accept=".xmind"
      :on-change="handleXmindImport"
    >
      <el-button class="hidden-trigger">上传</el-button>
    </el-upload>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRoute, useRouter } from 'vue-router'
import {
  CaretBottom,
  CaretTop,
  Delete as DeleteIcon,
  Download,
  Edit,
  Rank,
  Link,
  Plus,
  Search,
  Upload
} from '@element-plus/icons-vue'
import {
  fetchFolderTree,
  fetchUsers,
  fetchCases,
  deleteCase,
  batchDeleteCases,
  batchMoveCases,
  createCase,
  updateCase,
  fetchCaseDetail,
  importCasesExcel,
  importCasesXmind,
  exportCasesExcel,
  createFolder,
  updateFolder,
  deleteFolder,
  fetchPlans,
  fetchPlanCases,
  addPlanCases,
  createPlan
} from '../api'

const route = useRoute()
const router = useRouter()

const treeLoading = ref(false)
const tableLoading = ref(false)
const saving = ref(false)
const moving = ref(false)
const tableRef = ref(null)
const resizeObserver = ref(null)
const pageSwitching = ref(false)
const pageSizeUpdating = ref(false)

const folderTree = ref([])
const users = ref([])
const cases = ref([])
const allCases = ref([])
const total = ref(0)
const selectedFolderId = ref(null)
const selectedFolder = ref(null)
const selections = ref([])
const useClientPaging = ref(false)
const uploadRef = ref(null)
const xmindUploadRef = ref(null)

const isAllModulesSelected = computed(() => selectedFolder.value?.name === '全部模块')

const query = reactive({
  page: 1,
  size: 14,
  keyword: '',
  priority: '',
  type: '',
  ownerId: '',
  moduleId: '',
  sortField: 'updatedTime',
  sortOrder: 'desc'
})

const treeProps = { label: 'name', children: 'children', value: 'id' }

const flatFolders = computed(() => {
  const result = []
  const walk = (nodes = []) => {
    nodes.forEach((node) => {
      result.push({ id: node.id, name: node.name })
      if (node.children && node.children.length) {
        walk(node.children)
      }
    })
  }
  walk(folderTree.value)
  return result
})

const currentFolderTitle = computed(() => {
  const folderId = selectedFolderId.value || selectedFolder.value?.id || (route.query.folderId ? Number(route.query.folderId) : null)
  if (!folderId) return '所有用例'
  const path = resolveFolderPath(folderTree.value, folderId)
  return path || '所有用例'
})

const resolveFolderPath = (nodes = [], folderId, path = []) => {
  for (const node of nodes) {
    const nextPath = [...path, node.name]
    if (node.id === folderId) return nextPath.join('/')
    if (node.children && node.children.length) {
      const match = resolveFolderPath(node.children, folderId, nextPath)
      if (match) return match
    }
  }
  return ''
}

const currentFolderId = computed(() => {
  if (selectedFolderId.value) return selectedFolderId.value
  if (selectedFolder.value?.id) return selectedFolder.value.id
  if (route.query.folderId) return Number(route.query.folderId) || null
  return null
})

const hasSelection = computed(() => selections.value.length > 0)

const caseDialogVisible = ref(false)
const caseDialogTitle = ref('新建用例')
const editingId = ref(null)
const typeOptions = ['功能', '性能', '接口', 'UI', '安全', '兼容']
const caseForm = reactive({
  title: '',
  priority: '',
  type: '',
  moduleId: '',
  folderId: '',
  ownerId: '',
  precondition: '',
  steps: '',
  expectedResult: ''
})

const moveDialogVisible = ref(false)
const moveFolderId = ref('')
const folderDialogVisible = ref(false)
const editFolderDialogVisible = ref(false)
const savingFolder = ref(false)
const folderForm = reactive({
  name: '',
  parentId: ''
})
const editFolderForm = reactive({
  name: '',
  parentId: ''
})

const linkPlanDialogVisible = ref(false)
const linkPlanMode = ref('existing')
const linking = ref(false)
const planLoading = ref(false)
const selectedPlanId = ref('')
const planOptions = ref([])
const statusOptions = ['未开始', '进行中', '已完成']
const phaseOptions = ['冒烟测试', '功能测试', '集成测试', '回归测试', '验证测试']
const planForm = reactive({
  name: '',
  ownerId: '',
  status: '',
  phase: '',
  startTime: '',
  endTime: '',
  project: ''
})

const importPreviewVisible = ref(false)
const importBaseFolderId = ref(null)
const xmindPreviewVisible = ref(false)
const importXmindBaseFolderId = ref(null)
const importTemplateHref = computed(() =>
  importBaseFolderId.value ? '/按目录导入模板.xlsx' : '/根目录导入模板.xlsx'
)
const importPreviewTitle = computed(() =>
  importBaseFolderId.value ? '导入Excel（按当前目录）' : '导入Excel（按根目录）'
)
const xmindPreviewTitle = computed(() =>
  importXmindBaseFolderId.value ? '导入XMind（按当前目录）' : '导入XMind（按根目录）'
)
const xmindPreviewFolderText = computed(() =>
  importXmindBaseFolderId.value ? '导入到当前目录' : '导入到根目录'
)
const xmindPreviewImage = computed(() =>
  importXmindBaseFolderId.value ? '/按当前目录导入示意图.png' : '/根目录导入示例图.png'
)

const resetForm = () => {
  caseForm.title = ''
  caseForm.priority = ''
  caseForm.type = ''
  caseForm.moduleId = ''
  caseForm.folderId = selectedFolderId.value || ''
  caseForm.ownerId = ''
  caseForm.precondition = ''
  caseForm.steps = ''
  caseForm.expectedResult = ''
}

const resetPlanForm = () => {
  planForm.name = ''
  planForm.ownerId = ''
  planForm.status = ''
  planForm.phase = ''
  planForm.startTime = ''
  planForm.endTime = ''
  planForm.project = ''
}

const loadFolders = async () => {
  treeLoading.value = true
  try {
    folderTree.value = await fetchFolderTree()
  } finally {
    treeLoading.value = false
  }
}

const loadPlans = async () => {
  planLoading.value = true
  try {
    const data = await fetchPlans({ page: 1, size: 1000 })
    planOptions.value = data.list || []
  } finally {
    planLoading.value = false
  }
}

const formatPlanLabel = (plan) => {
  const owner = plan.ownerName ? ` / ${plan.ownerName}` : ''
  return `${plan.name}${owner}`
}

const loadUsers = async () => {
  users.value = await fetchUsers({ includeDisabled: true })
}

const loadCases = async (syncRoute = true) => {
  tableLoading.value = true
  try {
    if (syncRoute) {
      syncRouteQuery()
    }
    const baseParams = {
      keyword: query.keyword || undefined,
      priority: query.priority || undefined,
      type: query.type || undefined,
      ownerId: query.ownerId || undefined,
      moduleId: query.moduleId || undefined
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

    const folderIds = selectedFolder.value ? collectFolderIds(selectedFolder.value) : []

    const sortCases = (list) => {
      const sorted = [...list]
      const priorityRank = { P0: 4, P1: 3, P2: 2, P3: 1, P4: 0 }
      const orderFactor = query.sortOrder === 'asc' ? 1 : -1
      sorted.sort((a, b) => {
        if (query.sortField === 'priority') {
          const aRank = priorityRank[a.priority] ?? -1
          const bRank = priorityRank[b.priority] ?? -1
          if (aRank !== bRank) return (aRank - bRank) * orderFactor
        }
        const aTime = a.updatedTime ? Date.parse(a.updatedTime) : 0
        const bTime = b.updatedTime ? Date.parse(b.updatedTime) : 0
        if (aTime !== bTime) return (aTime - bTime) * orderFactor
        return ((a.id || 0) - (b.id || 0)) * orderFactor
      })
      return sorted
    }

    if (folderIds.length > 1) {
      useClientPaging.value = true
      const requests = folderIds.map((id) =>
        fetchCases({
          page: 1,
          size: 1000,
          ...baseParams,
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
      allCases.value = sortCases(Array.from(merged.values()))
      total.value = allCases.value.length
      const start = (query.page - 1) * query.size
      cases.value = allCases.value.slice(start, start + query.size)
    } else {
      useClientPaging.value = false
      const params = {
        page: query.page,
        size: query.size,
        ...baseParams,
        folderId: selectedFolderId.value || undefined
      }
      const data = await fetchCases(params)
      cases.value = sortCases(data.list || [])
      total.value = data.total || 0
    }
  } finally {
    tableLoading.value = false
    pageSwitching.value = false
    pageSizeUpdating.value = false
  }
}

const handleFolderClick = (node) => {
  selectedFolderId.value = node.id
  selectedFolder.value = node
  query.page = 1
  loadCases()
}

const handleSelectionChange = (rows) => {
  selections.value = rows
}

const handleRowClick = (row, column, event) => {
  if (!row || !row.id) return
  const target = event?.target
  if (target?.closest?.('.el-checkbox')) return
  if (target?.closest?.('.el-link')) return
  if (target?.closest?.('.el-button')) return
  goDetail(row)
}

const handlePageChange = (page) => {
  pageSwitching.value = true
  query.page = page
  if (useClientPaging.value) {
    const start = (query.page - 1) * query.size
    cases.value = allCases.value.slice(start, start + query.size)
    pageSwitching.value = false
    return
  }
  loadCases(false)
}

const resetFilters = () => {
  query.keyword = ''
  query.priority = ''
  query.type = ''
  query.ownerId = ''
  query.moduleId = ''
  query.sortField = 'updatedTime'
  query.sortOrder = 'desc'
  query.page = 1
  loadCases()
}

const syncRouteQuery = () => {
  const nextQuery = {
    ...route.query,
    folderId: selectedFolderId.value ? String(selectedFolderId.value) : undefined,
    keyword: query.keyword || undefined,
    priority: query.priority || undefined,
    type: query.type || undefined,
    ownerId: query.ownerId ? String(query.ownerId) : undefined,
    sortField: query.sortField || undefined,
    sortOrder: query.sortOrder || undefined,
    page: String(query.page || 1)
  }
  Object.keys(nextQuery).forEach((key) => {
    if (nextQuery[key] === undefined) {
      delete nextQuery[key]
    }
  })
  router.replace({ path: '/cases', query: nextQuery })
}

const updatePageSize = () => {
  if (query.size === 14) return
  if (tableLoading.value || pageSwitching.value || pageSizeUpdating.value) return
  const tableEl = tableRef.value?.$el
  const bodyWrapper = tableEl?.querySelector?.('.el-table__body-wrapper')
  if (!bodyWrapper) return
  const height = bodyWrapper.clientHeight
  if (!height) return
  const firstRow = bodyWrapper.querySelector?.('.el-table__row')
  const rowHeight = firstRow ? firstRow.getBoundingClientRect().height : 40
  if (!rowHeight) return
  const nextSize = Math.max(6, Math.floor((height - 4) / rowHeight))
  if (query.size === nextSize) return
  const currentPage = query.page
  query.size = nextSize
  const maxPage = Math.max(1, Math.ceil((total.value || 0) / nextSize))
  query.page = Math.min(currentPage, maxPage)
  if (useClientPaging.value) {
    const start = (query.page - 1) * query.size
    cases.value = allCases.value.slice(start, start + query.size)
    return
  }
  pageSizeUpdating.value = true
  loadCases(false)
}

const openCaseDialog = async (row) => {
  resetForm()
  editingId.value = null
  if (row && row.id) {
    caseDialogTitle.value = '编辑用例'
    editingId.value = row.id
    const detail = await fetchCaseDetail(row.id)
    Object.assign(caseForm, detail)
  } else {
    caseDialogTitle.value = '新建用例'
  }
  caseDialogVisible.value = true
}

const openLinkPlanDialog = async () => {
  if (!selections.value.length) {
    ElMessage.warning('请先选择用例')
    return
  }
  linkPlanMode.value = 'existing'
  selectedPlanId.value = ''
  resetPlanForm()
  linkPlanDialogVisible.value = true
  loadPlans()
}

const attachCasesToPlan = async (planId) => {
  const selected = selections.value
  const selectedIds = selected.map((item) => item.id)
  const planCases = await fetchPlanCases(planId)
  const existingIds = new Set((planCases || []).map((item) => item.caseId))
  const duplicated = selected.filter((item) => existingIds.has(item.id))
  const newIds = selectedIds.filter((id) => !existingIds.has(id))
  if (duplicated.length) {
    await ElMessageBox.alert(
      `以下用例已在计划中，将跳过：${duplicated.map((item) => item.title).join('、')}`,
      '提示',
      { type: 'warning' }
    )
  }
  if (!newIds.length) {
    ElMessage.warning('所选用例已全部在计划中')
    return false
  }
  await addPlanCases(planId, { caseIds: newIds })
  return true
}

const submitLinkPlan = async () => {
  if (!selections.value.length) {
    ElMessage.warning('请先选择用例')
    return
  }
  linking.value = true
  try {
    if (linkPlanMode.value === 'existing') {
      if (!selectedPlanId.value) {
        ElMessage.warning('请选择测试计划')
        return
      }
      const added = await attachCasesToPlan(selectedPlanId.value)
      if (added) {
        ElMessage.success('用例已添加到计划')
        linkPlanDialogVisible.value = false
      }
      return
    }
    if (
      !planForm.name ||
      !planForm.ownerId ||
      !planForm.status ||
      !planForm.startTime ||
      !planForm.endTime
    ) {
      ElMessage.warning('请补齐必填信息')
      return
    }
    if (planForm.startTime && planForm.endTime && planForm.startTime > planForm.endTime) {
      ElMessage.warning('开始时间不能晚于结束时间')
      return
    }
    const payload = {
      name: planForm.name,
      ownerId: planForm.ownerId,
      status: planForm.status,
      phase: planForm.phase,
      startTime: planForm.startTime || undefined,
      endTime: planForm.endTime || undefined,
      project: planForm.project
    }
    const created = await createPlan(payload)
    const newPlanId = typeof created === 'object' && created?.id ? created.id : created
    if (!newPlanId) {
      ElMessage.error('新建计划失败')
      return
    }
    await addPlanCases(newPlanId, {
      caseIds: selections.value.map((item) => item.id)
    })
    ElMessage.success('新建计划并导入用例成功')
    linkPlanDialogVisible.value = false
  } finally {
    linking.value = false
  }
}

const openImportPreview = () => {
  importBaseFolderId.value = null
  importPreviewVisible.value = true
}

const openImportPreviewCurrentFolder = () => {
  const folderId = currentFolderId.value
  if (!folderId) {
    ElMessage.warning('请先选择目录')
    return
  }
  importBaseFolderId.value = folderId
  importPreviewVisible.value = true
}

const confirmImport = () => {
  importPreviewVisible.value = false
  triggerImport()
}

const openXmindImportRoot = () => {
  importXmindBaseFolderId.value = null
  xmindPreviewVisible.value = true
}

const openXmindImportCurrentFolder = () => {
  const folderId = currentFolderId.value
  if (!folderId) {
    ElMessage.warning('请先选择目录')
    return
  }
  importXmindBaseFolderId.value = folderId
  xmindPreviewVisible.value = true
}

const confirmXmindImport = () => {
  xmindPreviewVisible.value = false
  triggerXmindImport()
}

const setSortOrder = (order) => {
  if (query.sortOrder === order) return
  query.sortOrder = order
  query.page = 1
  loadCases()
}

const toggleSortOrder = () => {
  const nextOrder = query.sortOrder === 'asc' ? 'desc' : 'asc'
  setSortOrder(nextOrder)
}

const handleSortFieldChange = () => {
  query.page = 1
  loadCases()
}

const submitCase = async () => {
  if (!caseForm.title || !caseForm.priority || !caseForm.type || !caseForm.folderId || !caseForm.ownerId) {
    ElMessage.warning('请补齐必填信息')
    return
  }
  saving.value = true
  try {
    const payload = {
      title: caseForm.title,
      priority: caseForm.priority,
      type: caseForm.type,
      moduleId: caseForm.moduleId,
      folderId: caseForm.folderId,
      ownerId: caseForm.ownerId,
      precondition: caseForm.precondition,
      steps: caseForm.steps,
      expectedResult: caseForm.expectedResult
    }
    if (editingId.value) {
      await updateCase(editingId.value, payload)
      ElMessage.success('更新成功')
    } else {
      await createCase(payload)
      ElMessage.success('创建成功')
    }
    caseDialogVisible.value = false
    loadCases()
  } finally {
    saving.value = false
  }
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm(`确认删除用例 ${row.title}？`, '提示', { type: 'warning' })
  await deleteCase(row.id)
  ElMessage.success('删除成功')
  loadCases()
}

const handleBatchDelete = async () => {
  if (!selections.value.length) {
    ElMessage.warning('请先选择用例')
    return
  }
  await ElMessageBox.confirm('确认批量删除所选用例？', '提示', { type: 'warning' })
  await batchDeleteCases({ ids: selections.value.map((item) => item.id) })
  ElMessage.success('批量删除成功')
  loadCases()
}

const openBatchMove = () => {
  if (!selections.value.length) {
    ElMessage.warning('请先选择用例')
    return
  }
  moveFolderId.value = null
  moveDialogVisible.value = true
}

const openFolderDialog = () => {
  folderForm.name = ''
  folderForm.parentId = selectedFolderId.value || ''
  folderDialogVisible.value = true
}

const openEditFolderDialog = () => {
  if (!selectedFolder.value) {
    ElMessage.warning('请先选择目录')
    return
  }
  if (isAllModulesSelected.value) {
    ElMessage.warning('全部模块不支持编辑')
    return
  }
  editFolderForm.name = selectedFolder.value.name || ''
  editFolderForm.parentId = selectedFolder.value.parentId || ''
  editFolderDialogVisible.value = true
}

const submitFolder = async () => {
  if (!folderForm.name.trim()) {
    ElMessage.warning('请输入目录名称')
    return
  }
  savingFolder.value = true
  try {
    await createFolder({
      name: folderForm.name.trim(),
      parentId: folderForm.parentId || undefined
    })
    ElMessage.success('目录已创建')
    folderDialogVisible.value = false
    await loadFolders()
  } finally {
    savingFolder.value = false
  }
}

const submitEditFolder = async () => {
  if (!selectedFolderId.value) {
    ElMessage.warning('请先选择目录')
    return
  }
  if (!editFolderForm.name.trim()) {
    ElMessage.warning('请输入目录名称')
    return
  }
  savingFolder.value = true
  try {
    await updateFolder(selectedFolderId.value, {
      name: editFolderForm.name.trim(),
      parentId: editFolderForm.parentId || undefined
    })
    ElMessage.success('目录已更新')
    editFolderDialogVisible.value = false
    await loadFolders()
  } finally {
    savingFolder.value = false
  }
}

const handleDeleteFolder = async () => {
  if (!selectedFolder.value) {
    ElMessage.warning('请先选择目录')
    return
  }
  if (isAllModulesSelected.value) {
    ElMessage.warning('全部模块不支持删除')
    return
  }
  await ElMessageBox.confirm(`确认删除目录 ${selectedFolder.value.name}？`, '提示', { type: 'warning' })
  try {
    await deleteFolder(selectedFolderId.value)
    ElMessage.success('目录已删除')
    selectedFolderId.value = null
    selectedFolder.value = null
    await loadFolders()
    loadCases()
  } catch (error) {
    const message = error?.message || ''
    if (message.includes('目录存在子节点') || message.includes('目录') || message.includes('用例')) {
      ElMessage.error('目录存在子节点或用例，无法删除')
      return
    }
    ElMessage.error('删除失败')
  }
}

const resolveFolderId = (value) => {
  if (!value) return null
  if (typeof value === 'object') return value.id ?? null
  return value
}

const submitBatchMove = async () => {
  const targetId = resolveFolderId(moveFolderId.value)
  if (!targetId) {
    ElMessage.warning('请选择目标目录')
    return
  }
  moving.value = true
  try {
    const ids = selections.value.map((item) => item.id)
    await batchMoveCases({
      ids,
      folderId: Number(targetId)
    })
    ElMessage.success('批量移动成功')
    moveDialogVisible.value = false
    loadCases()
  } finally {
    moving.value = false
  }
}

const formatDateTime = (value) => {
  if (!value) return '-'
  if (value.includes('T')) return value.replace('T', ' ')
  return value
}

const getCaseTypeClass = (value) => {
  if (value === '接口') return 'type-api'
  if (value === '兼容') return 'type-compat'
  if (value === '功能') return 'type-feature'
  if (value === '性能') return 'type-perf'
  if (value === 'UI') return 'type-ui'
  return 'type-default'
}

const showImportResult = async (result) => {
  const importedCount = result?.importedCount ?? 0
  const duplicates = Array.isArray(result?.duplicates) ? result.duplicates : []
  ElMessage.success(`导入成功，成功导入 ${importedCount} 条用例`)
  if (!duplicates.length) return
  const maxItems = 10
  const rows = duplicates.slice(0, maxItems)
  const rowsHtml = rows
    .map(
      (item, index) => `
          <div class="dup-row">
            <span class="dup-index">${index + 1}.</span>
            <span class="dup-module">${item.modulePath || '-'}</span>
            <span class="dup-title">${item.title || '-'}</span>
          </div>
        `
    )
    .join('')
  const moreTip = duplicates.length > maxItems
    ? `<div class="dup-more">... 还有 ${duplicates.length - maxItems} 条</div>`
    : ''
  await ElMessageBox.alert(
    `
        <div class="dup-table">
          <div class="dup-summary">共 ${duplicates.length} 条用例导入重复</div>
          <div class="dup-head">
            <span class="dup-head-index">序号</span>
            <span class="dup-head-module">模块</span>
            <span class="dup-head-title">用例标题</span>
          </div>
          ${rowsHtml}
          ${moreTip}
        </div>
      `,
    '导入提醒',
    { type: 'warning', dangerouslyUseHTMLString: true }
  )
}

const handleImport = async (file) => {
  const formData = new FormData()
  formData.append('file', file.raw)
  const params = importBaseFolderId.value ? { baseFolderId: Number(importBaseFolderId.value) } : undefined
  const result = await importCasesExcel(formData, params)
  await showImportResult(result)
  loadCases()
}

const handleXmindImport = async (file) => {
  const formData = new FormData()
  formData.append('file', file.raw)
  const params = importXmindBaseFolderId.value
    ? { baseFolderId: Number(importXmindBaseFolderId.value) }
    : undefined
  const result = await importCasesXmind(formData, params)
  await showImportResult(result)
  loadCases()
}

const triggerExport = async () => {
  const blob = await exportCasesExcel()
  const url = window.URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  const now = new Date()
  const pad = (value) => String(value).padStart(2, '0')
  const stamp = `${now.getFullYear()}${pad(now.getMonth() + 1)}${pad(now.getDate())}_${pad(now.getHours())}${pad(now.getMinutes())}${pad(now.getSeconds())}`
  link.download = `cases_${stamp}.xlsx`
  link.click()
  window.URL.revokeObjectURL(url)
}

const triggerExportCurrentFolder = async () => {
  const folderId = currentFolderId.value
  if (!folderId) {
    ElMessage.warning('请先选择目录')
    return
  }
  const blob = await exportCasesExcel({ folderId: Number(folderId) })
  const url = window.URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  const now = new Date()
  const pad = (value) => String(value).padStart(2, '0')
  const stamp = `${now.getFullYear()}${pad(now.getMonth() + 1)}${pad(now.getDate())}_${pad(now.getHours())}${pad(now.getMinutes())}${pad(now.getSeconds())}`
  link.download = `cases_${stamp}.xlsx`
  link.click()
  window.URL.revokeObjectURL(url)
}

const triggerImport = () => {
  const input = uploadRef.value?.$el?.querySelector('input')
  if (input) {
    input.click()
  }
}

const triggerXmindImport = () => {
  const input = xmindUploadRef.value?.$el?.querySelector('input')
  if (input) {
    input.click()
  }
}

const resolveExportFileName = (response, fallbackName) => {
  const header = response.headers.get('content-disposition') || ''
  const match = header.match(/filename\\*=UTF-8''([^;]+)|filename=\"?([^\";]+)\"?/i)
  const rawName = match?.[1] || match?.[2]
  if (!rawName) return fallbackName
  try {
    return decodeURIComponent(rawName)
  } catch {
    return rawName
  }
}

const exportXmind = async (folderId) => {
  const token = localStorage.getItem('token')
  const params = folderId ? `?folderId=${encodeURIComponent(folderId)}` : ''
  const response = await fetch(`/api/cases/export/xmind${params}`, {
    method: 'GET',
    headers: token
      ? { Authorization: `Bearer ${token}`, 'X-Token': token }
      : undefined
  })
  if (!response.ok) {
    ElMessage.error('导出失败')
    return
  }
  const blob = await response.blob()
  const fileName = resolveExportFileName(response, 'cases.xmind')
  const url = window.URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = fileName
  link.click()
  window.URL.revokeObjectURL(url)
}

const exportXmindCurrentFolder = async () => {
  const folderId = currentFolderId.value
  if (!folderId) {
    ElMessage.warning('请先选择目录')
    return
  }
  await exportXmind(Number(folderId))
}

const exportXmindAll = async () => {
  await exportXmind(null)
}

const goDetail = (row) => {
  router.push({ path: `/cases/${row.id}`, query: { from: route.fullPath } })
}

onMounted(async () => {
  await loadFolders()
  if (route.query.keyword) query.keyword = String(route.query.keyword)
  if (route.query.priority) query.priority = String(route.query.priority)
  if (route.query.type) query.type = String(route.query.type)
  if (route.query.ownerId) query.ownerId = Number(route.query.ownerId)
  if (route.query.sortField) query.sortField = String(route.query.sortField)
  if (route.query.sortOrder) query.sortOrder = String(route.query.sortOrder)
  if (route.query.page) query.page = Number(route.query.page) || 1
  const folderId = route.query.folderId ? Number(route.query.folderId) : null
  if (folderId) {
    const findNode = (nodes) => {
      for (const node of nodes) {
        if (node.id === folderId) return node
        if (node.children && node.children.length) {
          const match = findNode(node.children)
          if (match) return match
        }
      }
      return null
    }
    const node = findNode(folderTree.value)
    if (node) {
      selectedFolderId.value = node.id
      selectedFolder.value = node
    }
  }
  loadCases()
  loadUsers()
  await nextTick()
  updatePageSize()
  const bodyWrapper = tableRef.value?.$el?.querySelector?.('.el-table__body-wrapper')
  if (bodyWrapper && window.ResizeObserver) {
    resizeObserver.value = new ResizeObserver(() => {
      updatePageSize()
    })
    resizeObserver.value.observe(bodyWrapper)
  }
})

onBeforeUnmount(() => {
  if (resizeObserver.value) {
    resizeObserver.value.disconnect()
    resizeObserver.value = null
  }
})
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.case-layout {
  display: grid;
  grid-template-columns: 240px 1fr;
  gap: 16px;
  align-items: stretch;
  min-height: calc(100vh - 112px);
}

.import-preview {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.preview-title {
  font-weight: 600;
  color: #1f2937;
}

.preview-desc {
  font-size: 13px;
  color: #6b7280;
}

.preview-table {
  display: flex;
  flex-direction: column;
  gap: 8px;
  background: #f8f9fb;
  border-radius: 8px;
  padding: 10px;
}

.preview-row {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 8px;
}

.preview-row + .preview-row {
  grid-template-columns: repeat(3, minmax(0, 1fr));
}

.preview-cell {
  background: #ffffff;
  border: 1px dashed #e2e8f0;
  border-radius: 6px;
  padding: 6px 8px;
  font-size: 12px;
  color: #374151;
  text-align: center;
}

.preview-tip {
  font-size: 12px;
  color: #8c95a5;
}

.preview-link {
  margin-left: 12px;
}

.preview-block {
  display: flex;
  flex-direction: column;
  gap: 6px;
  padding: 10px;
  background: #f8f9fb;
  border-radius: 8px;
}

.preview-item {
  font-size: 12px;
  color: #374151;
  line-height: 1.5;
}

.import-icon {
  width: 18px;
  height: 18px;
  margin-right: 8px;
  object-fit: contain;
  vertical-align: middle;
}

.xmind-preview-image {
  width: 100%;
  max-height: 280px;
  object-fit: contain;
  border-radius: 10px;
  border: 1px solid #e2e8f0;
  background: #ffffff;
}

:global(.type-api) {
  color: #2563eb;
}

:global(.type-compat) {
  color: #16a34a;
}

:global(.type-feature) {
  color: #f59e0b;
}

:global(.type-perf) {
  color: #ef4444;
}

:global(.type-ui) {
  color: #8b5cf6;
}

:global(.type-default) {
  color: #6b7280;
}

:global(.dup-table) {
  margin-top: 6px;
  display: flex;
  flex-direction: column;
  gap: 6px;
  font-size: 13px;
  color: #374151;
}

:global(.dup-summary) {
  font-size: 13px;
  color: #6b7280;
}

:global(.dup-head),
:global(.dup-row) {
  display: grid;
  grid-template-columns: 48px 1.4fr 2fr;
  gap: 8px;
  align-items: start;
}

:global(.dup-head) {
  font-weight: 600;
  color: #6b7280;
  padding-bottom: 6px;
  border-bottom: 1px solid #e5eaf3;
}

:global(.dup-row) {
  padding: 6px 8px;
  border-radius: 6px;
  background: #f8f9fb;
  border: 1px solid #eef2f7;
}

:global(.dup-index) {
  color: #9ca3af;
  text-align: right;
  padding-right: 8px;
  border-right: 1px solid #e5eaf3;
}

:global(.dup-module) {
  color: #4b5563;
  word-break: break-word;
  padding-right: 8px;
  border-right: 1px solid #e5eaf3;
}

:global(.dup-title) {
  color: #111827;
  word-break: break-word;
}

:global(.dup-more) {
  font-size: 12px;
  color: #9ca3af;
  margin-top: 4px;
}

.case-tree,
.case-table {
  background: #ffffff;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 10px 30px rgba(20, 43, 90, 0.06);
  height: 100%;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

:global(.theme-dark) .case-tree,
:global(.theme-dark) .case-table {
  background: #111827;
  box-shadow: 0 10px 26px rgba(0, 0, 0, 0.3);
  color: #e5e7eb;
}

.panel-title {
  font-size: 15px;
  font-weight: 600;
}

:global(.theme-dark) .panel-title {
  color: #e5e7eb;
}

.panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
  gap: 16px;
}

.panel-header.compact {
  margin-bottom: 12px;
}

.panel-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.header-divider {
  height: 1px;
  background: #edf2f7;
  margin-bottom: 12px;
}

:global(.theme-dark) .header-divider {
  background: #1f2937;
}

.action-bar :deep(.el-button) {
  height: 32px;
  padding: 0 14px;
  border-radius: 8px;
}

.action-bar :deep(.el-button--default) {
  color: #4b5563;
  border-color: #e2e8f0;
}

.action-bar :deep(.el-button--default.is-disabled) {
  color: #9ca3af;
}

.action-bar :deep(.el-dropdown) {
  display: inline-flex;
}

.action-bar :deep(.el-dropdown .el-button) {
  height: 32px;
  border-radius: 8px;
}

.action-bar :deep(.el-dropdown .el-button-group .el-button:first-child) {
  border-top-right-radius: 0;
  border-bottom-right-radius: 0;
}

.action-bar :deep(.el-dropdown .el-button-group .el-button:last-child) {
  border-top-left-radius: 0;
  border-bottom-left-radius: 0;
}

.action-detail {
  color: #3b82f6;
}

.panel-actions :deep(.el-button),
.panel-actions :deep(.el-dropdown) {
  align-self: center;
}

.hidden-upload {
  position: absolute;
  width: 0;
  height: 0;
  overflow: hidden;
}

.hidden-trigger {
  display: none;
}

.priority-tag {
  border: none;
  font-weight: 600;
  font-size: 12px;
  padding: 0 10px;
  height: 22px;
  line-height: 22px;
  border-radius: 6px;
}

.priority-p0 {
  background: #ffefe9;
  color: #f44336;
}

.priority-p1 {
  background: #fff1f0;
  color: #ff6b57;
}

.priority-p2 {
  background: #eef4ff;
  color: #3a6ff7;
}

.priority-p3 {
  background: #ecfbf2;
  color: #20a05b;
}

.priority-p4 {
  background: #f2f4f7;
  color: #8c8c8c;
}

.case-type {
  font-weight: 600;
}

.filters {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.filter-right {
  display: flex;
  align-items: center;
  gap: 6px;
  flex-wrap: wrap;
  justify-content: flex-end;
}

.toolbar-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
}

.batch-actions {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  flex-shrink: 0;
}

.toolbar-row .filters {
  flex: 1;
}

.batch-actions .batch-btn {
  height: 30px;
  padding: 0 12px;
  border-radius: 6px;
  font-size: 12px;
  border-color: #e2e8f0;
  color: #4b5563;
  background: #f8fafc;
  box-shadow: 0 6px 14px rgba(15, 23, 42, 0.06);
  transition: transform 0.15s ease, box-shadow 0.15s ease, border-color 0.15s ease;
}

.batch-actions .batch-btn :deep(.el-icon) {
  font-size: 14px;
  margin-right: 6px;
}

:global(.theme-dark) .batch-actions .batch-btn {
  border-color: #1f2937;
  color: #cbd5e1;
  background: #0f172a;
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.35);
}

.batch-actions .batch-btn:hover {
  color: #2f4cdd;
  border-color: #cbd5f5;
  background: #f1f5ff;
  transform: translateY(-1px);
  box-shadow: 0 10px 22px rgba(37, 99, 235, 0.12);
}

.batch-actions .batch-btn:disabled {
  background: #f8fafc;
  border-color: #e5e7eb;
  color: #cbd5e1;
  box-shadow: none;
  transform: none;
}

.batch-actions .batch-btn.is-danger {
  color: #ef4444;
  border-color: #fecaca;
  background: #fff1f2;
}

.batch-actions .batch-btn.is-danger:hover {
  color: #dc2626;
  border-color: #fca5a5;
  background: #ffe4e6;
  box-shadow: 0 10px 20px rgba(239, 68, 68, 0.18);
}

.batch-actions .batch-btn.is-link-plan {
  color: #1d4ed8;
  border-color: #c7d2fe;
  background: linear-gradient(180deg, #eff6ff 0%, #e0e7ff 100%);
}

.batch-actions .batch-btn.is-link-plan:hover {
  color: #1e40af;
  border-color: #a5b4fc;
  background: linear-gradient(180deg, #e0e7ff 0%, #c7d2fe 100%);
  box-shadow: 0 10px 20px rgba(59, 130, 246, 0.18);
}

.toolbar-divider {
  height: 1px;
  background: #edf2f7;
  margin-bottom: 12px;
}

:global(.theme-dark) .toolbar-divider {
  background: #1f2937;
}

.title-ellipsis {
  display: inline-block;
  max-width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  vertical-align: bottom;
}

:global(.rect-tooltip) {
  border-radius: 6px;
  max-width: 360px;
  width: 360px;
  padding: 0;
  border: 1px solid #e2e8f0;
  background: #ffffff;
  color: #1f2937;
  box-shadow: 0 12px 28px rgba(15, 23, 42, 0.12);
}

:global(.rect-tooltip .el-popper__content) {
  max-width: 360px;
  width: 360px;
  white-space: normal;
  word-break: break-word;
  line-height: 1.5;
  padding: 8px 10px;
  font-size: 13px;
  color: #1f2937;
}

.filter-item {
  width: 140px;
}

.sort-select {
  width: 130px;
}

.sort-toggle {
  height: 32px;
  width: 34px;
  padding: 0;
  border-radius: 8px;
}

.sort-toggle :deep(.el-icon) {
  font-size: 14px;
}

.sort-group {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.action-bar :deep(.action-split .el-button) {
  border-radius: 12px;
  border-color: #dbe4ff;
  font-weight: 600;
  letter-spacing: 0.2px;
}

.action-bar :deep(.action-split .el-button--primary) {
  background: linear-gradient(135deg, #4f46e5, #3b82f6);
  border: none;
  box-shadow: 0 10px 20px rgba(59, 130, 246, 0.2);
}

.action-bar :deep(.action-split .el-button--primary:hover) {
  background: linear-gradient(135deg, #4338ca, #2563eb);
}

.action-bar :deep(.action-split .el-button--default) {
  color: #334155;
  background: #f8fafc;
}

.action-bar :deep(.action-split .el-button--default:hover) {
  color: #1e3a8a;
  background: #eef2ff;
  border-color: #c7d2fe;
}

.action-bar :deep(.action-split .el-button + .el-button) {
  margin-left: 0;
}

.action-bar :deep(.action-split .el-dropdown__caret-button) {
  width: 38px;
}

.action-bar :deep(.action-split .el-button-group .el-button:first-child) {
  padding-left: 18px;
  padding-right: 18px;
}

.action-bar :deep(.action-export .el-button--default) {
  background: #ffffff;
}

.pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.case-tree :deep(.el-tree) {
  flex: 1;
  overflow: auto;
  padding-right: 4px;
}

.case-table :deep(.el-table) {
  flex: 1;
}

.case-list {
  display: flex;
  flex-direction: column;
  flex: 1;
  min-height: 0;
}

.case-list :deep(.el-table) {
  flex: 1;
}

.case-table :deep(.el-table__row) {
  cursor: pointer;
}

.case-table :deep(.el-table__row .el-button),
.case-table :deep(.el-table__row .el-link),
.case-table :deep(.el-table__row .el-checkbox) {
  cursor: default;
}

.case-dialog-title {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
}

.case-dialog-subtitle {
  font-size: 12px;
  color: #64748b;
  margin-top: 4px;
}

:deep(.case-dialog .el-dialog) {
  border-radius: 16px;
  overflow: hidden;
  border: 1px solid #e6ebf2;
  box-shadow: 0 22px 40px rgba(15, 23, 42, 0.2);
}

:deep(.case-dialog .el-dialog__header) {
  margin-right: 0;
  padding: 18px 22px 14px;
  background: linear-gradient(135deg, #f5f7ff 0%, #ffffff 60%);
  border-bottom: 1px solid #edf2f7;
}

:deep(.case-dialog .el-dialog__body) {
  padding: 18px 22px 8px;
}

:deep(.case-dialog .el-dialog__footer) {
  padding: 8px 22px 18px;
}

:deep(.case-dialog .el-form-item__label) {
  color: #6b7280;
}

:deep(.case-dialog .el-input__wrapper),
:deep(.case-dialog .el-textarea__inner),
:deep(.case-dialog .el-select__wrapper) {
  border-radius: 10px;
  background: #f8fafc;
}

:deep(.case-dialog .el-textarea__inner) {
  box-shadow: none;
}

.case-form {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.form-section-title {
  font-size: 13px;
  font-weight: 600;
  color: #2f3b52;
  margin-bottom: 4px;
}

.form-divider {
  height: 1px;
  background: #edf2f7;
  margin: 0;
}

.case-dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

:deep(.case-dialog .el-button--primary) {
  background: linear-gradient(135deg, #4f46e5, #3b82f6);
  border: none;
  box-shadow: 0 10px 20px rgba(59, 130, 246, 0.24);
}

:deep(.case-dialog .el-button--primary:hover) {
  background: linear-gradient(135deg, #4338ca, #2563eb);
}

.folder-dialog-title {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
}

.folder-dialog-subtitle {
  font-size: 12px;
  color: #64748b;
  margin-top: 4px;
}

.folder-form {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.folder-dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

:deep(.folder-dialog .el-dialog) {
  border-radius: 16px;
  overflow: hidden;
  border: 1px solid #e6ebf2;
  box-shadow: 0 22px 40px rgba(15, 23, 42, 0.2);
}

:deep(.folder-dialog .el-dialog__header) {
  margin-right: 0;
  padding: 18px 22px 14px;
  background: linear-gradient(135deg, #f5f7ff 0%, #ffffff 60%);
  border-bottom: 1px solid #edf2f7;
}

:deep(.folder-dialog .el-dialog__body) {
  padding: 18px 22px 8px;
}

:deep(.folder-dialog .el-dialog__footer) {
  padding: 8px 22px 18px;
}

:deep(.folder-dialog .el-form-item__label) {
  color: #6b7280;
}

:deep(.folder-dialog .el-input__wrapper),
:deep(.folder-dialog .el-select__wrapper),
:deep(.folder-dialog .el-tree-select__wrapper) {
  border-radius: 10px;
  background: #f8fafc;
}

:deep(.folder-dialog .el-button--primary) {
  background: linear-gradient(135deg, #4f46e5, #3b82f6);
  border: none;
  box-shadow: 0 10px 20px rgba(59, 130, 246, 0.24);
}

:deep(.folder-dialog .el-button--primary:hover) {
  background: linear-gradient(135deg, #4338ca, #2563eb);
}

.panel-dialog-title {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
}

.panel-dialog-subtitle {
  font-size: 12px;
  color: #64748b;
  margin-top: 4px;
}

.panel-form {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.panel-dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

:deep(.panel-dialog .el-dialog) {
  border-radius: 16px;
  overflow: hidden;
  border: 1px solid #e6ebf2;
  box-shadow: 0 22px 40px rgba(15, 23, 42, 0.2);
}

:deep(.panel-dialog .el-dialog__header) {
  margin-right: 0;
  padding: 18px 22px 14px;
  background: linear-gradient(135deg, #f5f7ff 0%, #ffffff 60%);
  border-bottom: 1px solid #edf2f7;
}

:deep(.panel-dialog .el-dialog__body) {
  padding: 18px 22px 8px;
}

:deep(.panel-dialog .el-dialog__footer) {
  padding: 8px 22px 18px;
}

:deep(.panel-dialog .el-form-item__label) {
  color: #6b7280;
}

:deep(.panel-dialog .el-input__wrapper),
:deep(.panel-dialog .el-select__wrapper),
:deep(.panel-dialog .el-tree-select__wrapper),
:deep(.panel-dialog .el-date-editor) {
  border-radius: 10px;
  background: #f8fafc;
}

:deep(.panel-dialog .el-button--primary) {
  background: linear-gradient(135deg, #4f46e5, #3b82f6);
  border: none;
  box-shadow: 0 10px 20px rgba(59, 130, 246, 0.24);
}

:deep(.panel-dialog .el-button--primary:hover) {
  background: linear-gradient(135deg, #4338ca, #2563eb);
}

@media (max-width: 1024px) {
  .case-layout {
    grid-template-columns: 1fr;
  }
}
</style>

