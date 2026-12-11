<template>
  <div class="page">
    <el-card shadow="never" class="panel">
      <template #header>
        <div class="panel-header">
          <div class="title">员工管理</div>
          <el-button type="primary" @click="openUserDialog()">新建员工</el-button>
        </div>
      </template>

      <div class="filters">
        <el-input v-model="query.keyword" placeholder="搜索账号/姓名" clearable class="filter-item" />
        <el-select v-model="query.status" placeholder="状态" clearable class="filter-item">
          <el-option label="启用" value="ENABLED" />
          <el-option label="禁用" value="DISABLED" />
        </el-select>
        <el-button type="primary" @click="loadUsers">查询</el-button>
        <el-button @click="resetFilters">重置</el-button>
      </div>

      <el-table
        v-loading="loading"
        :data="users"
        :row-class-name="tableRowClassName"
        style="width: 100%;"
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="账号" min-width="180">
          <template #default="scope">
            <span>{{ scope.row.username }}</span>
            <el-tag v-if="isSuper(scope.row)" size="small" class="super-tag">超级管理员</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="姓名" min-width="160" />
        <el-table-column label="状态" width="200">
          <template #default="scope">
            <div class="status-switch">
              <el-switch
                v-model="scope.row.status"
                active-value="ENABLED"
                inactive-value="DISABLED"
                @change="handleStatusSwitch(scope.row)"
              />
              <span class="status-text">
                {{ scope.row.status === 'ENABLED' ? '启用' : '禁用' }}
              </span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" min-width="180">
          <template #default="scope">
            {{ formatDateTime(scope.row.createdTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="260">
          <template #default="scope">
            <el-button link type="primary" @click="openUserDialog(scope.row)">
              编辑
            </el-button>
            <el-button link type="warning" @click="openPasswordDialog(scope.row)">
              重置密码
            </el-button>
            <el-button link type="danger" @click="handleDelete(scope.row)">
              删除
            </el-button>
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

    <el-dialog v-model="userDialogVisible" width="520px" class="user-dialog">
      <template #header>
        <div class="user-dialog-title">{{ userDialogTitle }}</div>
        <div class="user-dialog-subtitle">填写员工信息</div>
      </template>
      <el-form label-width="90px" :model="userForm" class="user-form">
        <el-form-item label="账号" required>
          <el-input v-model="userForm.username" :disabled="editingId" />
        </el-form-item>
        <el-form-item label="密码" v-if="!editingId" required>
          <el-input v-model="userForm.password" type="password" show-password />
        </el-form-item>
        <el-form-item label="姓名" required>
          <el-input v-model="userForm.name" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="userForm.status">
            <el-option label="启用" value="ENABLED" />
            <el-option label="禁用" value="DISABLED" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="user-dialog-footer">
          <el-button @click="userDialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="saving" @click="submitUser">保存</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="passwordDialogVisible" width="420px" class="user-dialog">
      <template #header>
        <div class="user-dialog-title">重置密码</div>
        <div class="user-dialog-subtitle">设置员工新密码</div>
      </template>
      <el-form label-width="90px" class="user-form">
        <el-form-item label="新密码" required>
          <el-input v-model="newPassword" type="password" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="user-dialog-footer">
          <el-button @click="passwordDialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="saving" @click="submitPassword">确认</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="verifyDialogVisible" width="420px" class="user-dialog">
      <template #header>
        <div class="user-dialog-title">验证超级管理员</div>
        <div class="user-dialog-subtitle">请输入管理员密码确认操作</div>
      </template>
      <el-form label-width="120px" class="user-form">
        <el-form-item label="管理员账号">
          <el-input :model-value="superAdminUsername" disabled />
        </el-form-item>
        <el-form-item label="管理员密码" required>
          <el-input v-model="verifyPassword" type="password" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="user-dialog-footer">
          <el-button @click="verifyDialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="verifying" @click="submitVerify">验证</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  login,
  fetchUsersManage,
  createUser,
  updateUser,
  resetUserPassword,
  updateUserStatus,
  deleteUser
} from '../api'

const loading = ref(false)
const saving = ref(false)
const users = ref([])
const total = ref(0)

const query = reactive({
  page: 1,
  size: 14,
  keyword: '',
  status: ''
})

const userDialogVisible = ref(false)
const userDialogTitle = ref('新建员工')
const editingId = ref(null)
const userForm = reactive({
  username: '',
  password: '',
  name: '',
  status: 'ENABLED'
})

const passwordDialogVisible = ref(false)
const passwordUserId = ref(null)
const newPassword = ref('')

const verifyDialogVisible = ref(false)
const verifying = ref(false)
const verifyPassword = ref('')
const pendingPasswordUser = ref(null)
const superAdminUsername = 'xialongyang'
const verifyValidUntil = ref(0)

const isSuper = (row) => row && row.username === superAdminUsername
const tableRowClassName = ({ row }) => (isSuper(row) ? 'super-row' : '')

const resetForm = () => {
  userForm.username = ''
  userForm.password = ''
  userForm.name = ''
  userForm.status = 'ENABLED'
}

const loadUsers = async () => {
  loading.value = true
  try {
    const params = {
      page: query.page,
      size: query.size,
      keyword: query.keyword || undefined,
      status: query.status || undefined
    }
    const data = await fetchUsersManage(params)
    const items = data.items || []
    const superUser = items.find((item) => isSuper(item))
    const rest = items.filter((item) => !isSuper(item))
    users.value = superUser ? [superUser, ...rest] : rest
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

const handlePageChange = (page) => {
  query.page = page
  loadUsers()
}

const resetFilters = () => {
  query.keyword = ''
  query.status = ''
  query.page = 1
  loadUsers()
}

const formatDateTime = (value) => {
  if (!value) return '-'
  if (value.includes('T')) return value.replace('T', ' ')
  return value
}

const openUserDialog = (row) => {
  if (row && isSuper(row)) {
    ElMessage.warning('超级管理员不可操作')
    return
  }
  resetForm()
  editingId.value = null
  if (row && row.id) {
    userDialogTitle.value = '编辑员工'
    editingId.value = row.id
    userForm.username = row.username
    userForm.name = row.name
    userForm.status = row.status
  } else {
    userDialogTitle.value = '新建员工'
  }
  userDialogVisible.value = true
}

const submitUser = async () => {
  if (!userForm.username || !userForm.name || (!editingId.value && !userForm.password)) {
    ElMessage.warning('请补齐必填信息')
    return
  }
  saving.value = true
  try {
    if (editingId.value) {
      await updateUser(editingId.value, {
        name: userForm.name,
        status: userForm.status
      })
      ElMessage.success('更新成功')
    } else {
      await createUser({
        username: userForm.username,
        password: userForm.password,
        name: userForm.name,
        status: userForm.status
      })
      ElMessage.success('创建成功')
    }
    userDialogVisible.value = false
    loadUsers()
  } finally {
    saving.value = false
  }
}

const openPasswordDialog = (row) => {
  if (isSuper(row)) {
    ElMessage.warning('超级管理员不可操作')
    return
  }
  passwordUserId.value = row.id
  newPassword.value = ''
  if (verifyValidUntil.value > Date.now()) {
    passwordDialogVisible.value = true
    return
  }
  pendingPasswordUser.value = row
  verifyPassword.value = ''
  verifyDialogVisible.value = true
}

const submitVerify = async () => {
  if (!verifyPassword.value) {
    ElMessage.warning('请输入超级管理员密码')
    return
  }
  verifying.value = true
  try {
    await login({ username: superAdminUsername, password: verifyPassword.value })
    verifyDialogVisible.value = false
    passwordUserId.value = pendingPasswordUser.value?.id || null
    newPassword.value = ''
    if (!passwordUserId.value) {
      ElMessage.error('未获取到目标员工')
      return
    }
    verifyValidUntil.value = Date.now() + 5 * 60 * 1000
    passwordDialogVisible.value = true
  } finally {
    verifying.value = false
  }
}

const submitPassword = async () => {
  if (!newPassword.value) {
    ElMessage.warning('请输入新密码')
    return
  }
  saving.value = true
  try {
    await resetUserPassword(passwordUserId.value, { password: newPassword.value })
    ElMessage.success('密码已重置')
    passwordDialogVisible.value = false
  } finally {
    saving.value = false
  }
}

const handleStatusSwitch = async (row) => {
  if (isSuper(row)) {
    ElMessage.warning('超级管理员不可操作')
    row.status = row.status === 'ENABLED' ? 'DISABLED' : 'ENABLED'
    return
  }
  const nextStatus = row.status === 'ENABLED' ? 'ENABLED' : 'DISABLED'
  await updateUserStatus(row.id, { status: nextStatus })
  ElMessage.success('状态已更新')
  loadUsers()
}

const handleDelete = async (row) => {
  if (isSuper(row)) {
    ElMessage.warning('超级管理员不可操作')
    return
  }
  await ElMessageBox.confirm(`确认删除员工 ${row.name}？`, '提示', { type: 'warning' })
  await deleteUser(row.id)
  ElMessage.success('删除成功')
  loadUsers()
}

onMounted(() => {
  loadUsers()
})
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
  gap: 12px;
  margin-bottom: 16px;
}

.filter-item {
  width: 180px;
}

.pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: auto;
  padding-top: 16px;
}

.super-tag {
  margin-left: 6px;
  background: #eef2ff;
  color: #4c6ef5;
  border: none;
}

.super-row :deep(td) {
  background: #f4f7ff;
  font-weight: 600;
}

.status-switch {
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.status-text {
  color: #4b5563;
}

.panel :deep(.el-table) {
  flex: 1;
}

.panel :deep(.el-card__body) {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.user-dialog-title {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
}

.user-dialog-subtitle {
  font-size: 12px;
  color: #64748b;
  margin-top: 4px;
}

.user-form {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.user-dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

:deep(.user-dialog .el-dialog) {
  border-radius: 16px;
  overflow: hidden;
  border: 1px solid #e6ebf2;
  box-shadow: 0 22px 40px rgba(15, 23, 42, 0.2);
}

:deep(.user-dialog .el-dialog__header) {
  margin-right: 0;
  padding: 18px 22px 14px;
  background: linear-gradient(135deg, #f5f7ff 0%, #ffffff 60%);
  border-bottom: 1px solid #edf2f7;
}

:deep(.user-dialog .el-dialog__body) {
  padding: 18px 22px 8px;
}

:deep(.user-dialog .el-dialog__footer) {
  padding: 8px 22px 18px;
}

:deep(.user-dialog .el-form-item__label) {
  color: #6b7280;
}

:deep(.user-dialog .el-input__wrapper),
:deep(.user-dialog .el-select__wrapper) {
  border-radius: 10px;
  background: #f8fafc;
}

:deep(.user-dialog .el-button--primary) {
  background: linear-gradient(135deg, #4f46e5, #3b82f6);
  border: none;
  box-shadow: 0 10px 20px rgba(59, 130, 246, 0.24);
}

:deep(.user-dialog .el-button--primary:hover) {
  background: linear-gradient(135deg, #4338ca, #2563eb);
}
</style>
