<template>
  <div class="login-page">
    <div class="login-content">
      <div class="brand">
        <img class="brand-logo" src="/yang_logo.png" alt="智测云 logo" />
        <div class="brand-name">
          智测云<span class="brand-sub">——测试用例一体化平台</span>
        </div>
      </div>
      <div class="login-card">
        <div class="login-title">{{ isRegister ? '注册账号' : '登录' }}</div>
        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          :validate-on-rule-change="false"
          label-position="top"
          @submit.prevent
        >
          <el-form-item label="账号" prop="username">
            <el-input v-model="form.username" placeholder="3-64 位字母、数字或下划线" />
          </el-form-item>
          <el-form-item v-if="isRegister" label="姓名" prop="name">
            <el-input v-model="form.name" placeholder="用于页面展示，可留空" />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input
              v-model="form.password"
              type="password"
              show-password
              placeholder="请输入密码"
            />
          </el-form-item>
          <el-form-item v-if="isRegister" label="确认密码" prop="confirmPassword">
            <el-input
              v-model="form.confirmPassword"
              type="password"
              show-password
              placeholder="请再次输入密码"
            />
          </el-form-item>
          <el-button type="primary" class="login-btn" :loading="loading" @click="handleSubmit">
            {{ isRegister ? '注册并登录' : '登录' }}
          </el-button>
        </el-form>
        <div class="login-switch">
          <template v-if="isRegister">
            已有账号？<a @click="switchMode(false)">返回登录</a>
          </template>
          <template v-else>
            还没有账号？<a @click="switchMode(true)">立即注册</a>
          </template>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, nextTick, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { fetchUsersManage, login, register } from '../api'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)
const isRegister = ref(false)

const form = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  name: ''
})

const rules = computed(() => ({
  username: [
    { required: true, message: '请输入账号', trigger: 'blur' },
    ...(isRegister.value
      ? [
          { min: 3, max: 64, message: '账号长度需为 3-64 位', trigger: 'blur' },
          { pattern: /^[A-Za-z0-9_]+$/, message: '账号只能包含字母、数字或下划线', trigger: 'blur' }
        ]
      : [])
  ],
  name: isRegister.value
    ? [{ max: 64, message: '姓名不能超过 64 位', trigger: 'blur' }]
    : [],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    ...(isRegister.value
      ? [{ min: 6, max: 64, message: '密码长度需为 6-64 位', trigger: 'blur' }]
      : [])
  ],
  confirmPassword: isRegister.value
    ? [
        { required: true, message: '请再次输入密码', trigger: 'blur' },
        {
          validator: (_rule, value, callback) => {
            if (!value) {
              callback(new Error('请再次输入密码'))
              return
            }
            if (value !== form.password) {
              callback(new Error('两次输入的密码不一致'))
              return
            }
            callback()
          },
          trigger: 'blur'
        }
      ]
    : []
}))

const updateRecentAccounts = (account, name) => {
  if (!account) return
  const key = 'recentAccounts'
  let list = []
  try {
    const parsed = JSON.parse(localStorage.getItem(key) || '[]')
    if (Array.isArray(parsed)) list = parsed
  } catch {
    list = []
  }
  const cutoff = Date.now() - 30 * 24 * 60 * 60 * 1000
  const next = list.filter(
    (item) => item.account !== account && (item.lastUsed || 0) >= cutoff
  )
  next.unshift({ account, name: name || '', lastUsed: Date.now() })
  localStorage.setItem(key, JSON.stringify(next.slice(0, 5)))
}

const switchMode = (registerMode) => {
  isRegister.value = registerMode
  form.password = ''
  form.confirmPassword = ''
  nextTick(() => formRef.value?.clearValidate())
}

const finishLogin = (data) => {
  localStorage.setItem('token', data.token)
  localStorage.setItem('userName', data.name || '')
  localStorage.setItem('userAccount', form.username || '')
  updateRecentAccounts(form.username || '', data.name || '')
  sessionStorage.setItem('notifyAutoOpen', '1')
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
  } catch {
    return
  }
  loading.value = true
  try {
    if (isRegister.value) {
      const data = await register({
        username: form.username.trim(),
        password: form.password,
        name: form.name.trim()
      })
      finishLogin(data)
      ElMessage.success('注册成功，已自动登录')
      router.push('/home')
      return
    }

    const data = await login({ username: form.username, password: form.password })
    localStorage.setItem('token', data.token)
    let disabled = data.status === 'DISABLED'
    if (!disabled) {
      try {
        const users = await fetchUsersManage({ page: 1, size: 10, keyword: form.username })
        const list = users?.items || []
        const match = list.find((item) => item.username === form.username)
        if (match?.status === 'DISABLED') disabled = true
      } catch {
        // 状态校验失败不阻断登录，后端仍会校验 token
      }
    }
    if (disabled) {
      localStorage.removeItem('token')
      ElMessage.error('账号已被禁用')
      return
    }
    finishLogin(data)
    ElMessage.success('登录成功')
    router.push('/home')
  } catch {
    // 错误提示已由 http 拦截器统一展示
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: radial-gradient(circle at top, #f1f5ff 0%, #f6f7fb 45%, #fdfdfd 100%);
}

.login-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 32px;
  width: 100%;
  max-width: 480px;
  padding: 0 16px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 4px;
  justify-content: center;
  width: 100%;
}

.brand-logo {
  width: 82px;
  height: 82px;
  object-fit: contain;
}

.brand-name {
  font-size: 32px;
  font-weight: 700;
  color: #1f2937;
  letter-spacing: 0.9px;
  display: flex;
  align-items: baseline;
  gap: 6px;
  flex-wrap: wrap;
}

.brand-sub {
  font-size: 14px;
  font-weight: 500;
  color: #94a3b8;
}

.login-card {
  width: 100%;
  padding: 40px;
  background: #ffffff;
  border-radius: 16px;
  box-shadow: 0 18px 40px rgba(46, 72, 135, 0.12);
  border: 1px solid rgba(226, 232, 240, 0.8);
}

.login-title {
  font-size: 22px;
  font-weight: 700;
  margin-bottom: 28px;
  text-align: center;
  color: #1f2937;
}

.login-btn {
  width: 100%;
}

.login-switch {
  margin-top: 18px;
  text-align: center;
  font-size: 13px;
  color: #64748b;
}

.login-switch a {
  color: #2563eb;
  font-weight: 600;
  cursor: pointer;
}

.login-switch a:hover {
  text-decoration: underline;
}
</style>
