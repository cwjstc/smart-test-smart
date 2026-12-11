<template>
  <div class="login-page">
    <div class="login-content">
      <div class="brand">
        <img class="brand-logo" src="/yang_logo.png" alt="Yang logo" />
        <div class="brand-name">
          Yang<span class="brand-sub">——测试用例一体式平台</span>
        </div>
      </div>
      <div class="login-card">
        <div class="login-title">登录</div>
        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-position="top"
          @submit.prevent
        >
          <el-form-item label="账号" prop="username">
            <el-input v-model="form.username" placeholder="请输入账号" />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input v-model="form.password" type="password" show-password placeholder="请输入密码" />
          </el-form-item>
          <el-button type="primary" class="login-btn" :loading="loading" @click="handleLogin">
            登录
          </el-button>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { fetchUsersManage, login } from '../api'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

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

const handleLogin = async () => {
  await formRef.value.validate()
  loading.value = true
  try {
    const data = await login(form)
    localStorage.setItem('token', data.token)
    const userData = data || {}
    const userStatus = userData.status
    let disabled = userStatus === 'DISABLED'
    if (!disabled) {
      try {
        const users = await fetchUsersManage({ page: 1, size: 10, keyword: form.username })
        const list = users?.items || []
        const match = list.find((item) => item.username === form.username)
        if (match?.status === 'DISABLED') disabled = true
      } catch {
        // ignore status check errors
      }
    }
    if (disabled) {
      localStorage.removeItem('token')
      ElMessage.error('账号已被禁用')
      return
    }
    localStorage.setItem('userName', userData.name || '')
    localStorage.setItem('userAccount', form.username || '')
    updateRecentAccounts(form.username || '', userData.name || '')
    sessionStorage.setItem('notifyAutoOpen', '1')
    ElMessage.success('登录成功')
    router.push('/home')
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
</style>
