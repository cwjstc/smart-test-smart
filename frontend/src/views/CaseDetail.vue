<template>
  <div class="page">
    <el-card shadow="never" class="detail-card" v-loading="loading">
      <template #header>
        <div class="card-header">
          <div class="title">用例详情</div>
          <el-button type="primary" plain class="back-btn" @click="goBack">返回</el-button>
        </div>
      </template>
      <el-descriptions :column="2" border label-width="120px" class="case-desc">
        <el-descriptions-item label="ID">{{ detail.id }}</el-descriptions-item>
        <el-descriptions-item label="标题">
          <el-tooltip
            v-if="(detail.title || '').length > 40"
            :content="detail.title"
            placement="top"
          >
            <span class="ellipsis">{{ detail.title }}</span>
          </el-tooltip>
          <span v-else class="ellipsis">{{ detail.title || '-' }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="优先级">
          <span :class="`priority-tag priority-${(detail.priority || '').toLowerCase()}`">
            {{ detail.priority || '-' }}
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="类型">
          <span :class="['case-type', getCaseTypeClass(detail.type)]">
            {{ detail.type || '-' }}
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="负责人">{{ detail.ownerName }}</el-descriptions-item>
        <el-descriptions-item label="目录（模块）">{{ folderName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="最新更改人">
          {{ detail.updatedByName || detail.ownerName || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ formatDateTime(detail.updatedTime) }}</el-descriptions-item>
      </el-descriptions>
      <el-divider />
      <div class="section">
        <div class="section-title">前置条件</div>
        <div class="section-body">
          <el-tooltip
            v-if="(detail.precondition || '').length > 120"
            placement="top"
            popper-class="rect-tooltip"
            :show-after="120"
            effect="light"
          >
            <template #content>
              <div class="rect-tooltip-content">{{ detail.precondition }}</div>
            </template>
            <div class="clamp-text">{{ detail.precondition }}</div>
          </el-tooltip>
          <div v-else class="clamp-text">{{ detail.precondition || '-' }}</div>
        </div>
      </div>
      <div class="section">
        <div class="section-title">测试步骤</div>
        <div class="section-body">
          <el-tooltip
            v-if="(detail.steps || '').length > 120"
            placement="top"
            popper-class="rect-tooltip"
            :show-after="120"
            effect="light"
          >
            <template #content>
              <div class="rect-tooltip-content">{{ detail.steps }}</div>
            </template>
            <div class="clamp-text">{{ detail.steps }}</div>
          </el-tooltip>
          <div v-else class="clamp-text">{{ detail.steps || '-' }}</div>
        </div>
      </div>
      <div class="section">
        <div class="section-title">预期结果</div>
        <div class="section-body">
          <el-tooltip
            v-if="(detail.expectedResult || '').length > 120"
            placement="top"
            popper-class="rect-tooltip"
            :show-after="120"
            effect="light"
          >
            <template #content>
              <div class="rect-tooltip-content">{{ detail.expectedResult }}</div>
            </template>
            <div class="clamp-text">{{ detail.expectedResult }}</div>
          </el-tooltip>
          <div v-else class="clamp-text">{{ detail.expectedResult || '-' }}</div>
        </div>
      </div>
    </el-card>

    <el-card shadow="never" class="comment-entry">
      <div class="comment-entry-bg" aria-hidden="true"></div>
      <div class="comment-entry-main">
        <div class="comment-entry-head">
          <div class="comment-entry-body">
            <div class="comment-entry-title">
              评论
              <span class="comment-entry-count">{{ comments.length }}</span>
            </div>
            <div class="comment-entry-sub">集中查看与发布讨论，避免打断页面阅读</div>
          </div>
        </div>
        <div class="comment-entry-user">
          <span class="comment-entry-avatar">{{ currentUserInitial }}</span>
          <div class="comment-entry-user-info">
            <div class="comment-entry-user-name">{{ currentUserName }}</div>
            <div class="comment-entry-user-account">{{ currentUserAccount ? `@${currentUserAccount}` : '' }}</div>
          </div>
        </div>
        <el-form class="comment-entry-form" @submit.prevent>
          <el-form-item>
            <div class="comment-input-wrap">
              <el-input
                ref="commentInputRef"
                v-model="comment"
                type="textarea"
                rows="2"
                placeholder="输入评论"
              />
              <el-popover
                placement="top-start"
                :width="300"
                trigger="click"
                popper-class="emoji-popper"
              >
                <div class="emoji-grid">
                  <button
                    v-for="item in emojiList"
                    :key="item"
                    type="button"
                    class="emoji-item"
                    @click="insertEmoji(item)"
                  >
                    {{ item }}
                  </button>
                </div>
                <template #reference>
                  <button type="button" class="emoji-btn" title="表情">
                    😊
                  </button>
                </template>
              </el-popover>
            </div>
          </el-form-item>
          <el-button type="primary" :loading="submitting" @click.stop="submitComment">
            提交评论
          </el-button>
          <el-button plain class="comment-entry-btn ghost-btn" @click.stop="openCommentDrawer">
            查看全部评论
          </el-button>
        </el-form>
      </div>
      <div class="comment-entry-preview" @click.stop>
        <div class="preview-title">最新评论（最近5条）</div>
        <div v-if="comments.length" class="preview-list">
          <div v-for="item in comments.slice(0, 5)" :key="item.id" class="preview-item">
            <div class="preview-meta">
              <span class="preview-author">{{ item.createdByName || '-' }}</span>
              <span class="preview-time">{{ formatDateTime(item.createdTime) }}</span>
            </div>
            <div class="preview-content">{{ item.content }}</div>
          </div>
        </div>
        <div v-else class="preview-empty">暂无评论</div>
      </div>
    </el-card>

    <el-drawer
      v-model="commentDrawerVisible"
      title="评论"
      size="420px"
      direction="rtl"
      class="comment-drawer"
    >
      <div class="comment-panel">
        <div class="drawer-user">
          <span class="comment-entry-avatar">{{ currentUserInitial }}</span>
          <div class="drawer-user-info">
            <div class="drawer-user-name">{{ currentUserName }}</div>
            <div class="drawer-user-account">{{ currentUserAccount ? `@${currentUserAccount}` : '' }}</div>
          </div>
        </div>
        <el-form class="comment-form" @submit.prevent>
          <el-form-item>
            <div class="comment-input-wrap">
              <el-input
                ref="drawerCommentInputRef"
                v-model="comment"
                type="textarea"
                rows="2"
                placeholder="输入评论"
              />
              <el-popover
                placement="top-start"
                :width="300"
                trigger="click"
                popper-class="emoji-popper"
              >
                <div class="emoji-grid">
                  <button
                    v-for="item in emojiList"
                    :key="item"
                    type="button"
                    class="emoji-item"
                    @click="insertEmoji(item, drawerCommentInputRef)"
                  >
                    {{ item }}
                  </button>
                </div>
                <template #reference>
                  <button type="button" class="emoji-btn" title="表情">
                    😊
                  </button>
                </template>
              </el-popover>
            </div>
          </el-form-item>
          <el-button type="primary" :loading="submitting" @click="submitComment">
            提交评论
          </el-button>
        </el-form>
        <el-divider />
        <div class="comment-scroll">
          <el-empty v-if="!comments.length" description="暂无评论" />
          <div v-else class="comment-list">
            <div v-for="item in comments" :key="item.id" class="comment-item">
              <div class="comment-meta">
                <span class="comment-author">{{ item.createdByName }}</span>
                <span class="comment-time">{{ formatDateTime(item.createdTime) }}</span>
              </div>
              <div class="comment-content">{{ item.content }}</div>
            </div>
          </div>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { fetchCaseDetail, fetchCaseComments, createCaseComment, fetchFolderTree } from '../api'

const route = useRoute()
const router = useRouter()
const caseId = Number(route.params.id)

const loading = ref(false)
const submitting = ref(false)
const detail = ref({})
const comments = ref([])
const comment = ref('')
const folderName = ref('')
const commentInputRef = ref(null)
const drawerCommentInputRef = ref(null)
const currentUserName = ref(localStorage.getItem('userName') || '当前用户')
const currentUserAccount = ref(localStorage.getItem('userAccount') || '')
const currentUserInitial = computed(() =>
  (currentUserName.value || currentUserAccount.value || 'U').slice(0, 1).toUpperCase()
)

const emojiList = [
  '😀', '😁', '😂', '🤣', '😅', '😊', '😍', '😘',
  '😎', '😏', '😢', '😭', '😡', '🤔', '👍', '🙏',
  '🎉', '💯', '🌹', '🎁'
]

const insertEmoji = (emoji, targetRef = commentInputRef) => {
  const input =
    targetRef.value?.textarea ||
    targetRef.value?.input ||
    targetRef.value?.$el?.querySelector('textarea')
  const text = comment.value || ''
  if (input && typeof input.selectionStart === 'number') {
    const start = input.selectionStart
    const end = input.selectionEnd
    comment.value = `${text.slice(0, start)}${emoji}${text.slice(end)}`
    nextTick(() => {
      input.focus()
      const pos = start + emoji.length
      input.setSelectionRange(pos, pos)
    })
    return
  }
  comment.value = `${text}${emoji}`
}
const commentDrawerVisible = ref(false)

const resolveFolderPath = (nodes, folderId, path = []) => {
  for (const node of nodes) {
    const currentPath = [...path, node.name]
    if (node.id === folderId) return currentPath.join('/')
    if (node.children && node.children.length) {
      const match = resolveFolderPath(node.children, folderId, currentPath)
      if (match) return match
    }
  }
  return ''
}

const loadDetail = async () => {
  loading.value = true
  try {
    detail.value = await fetchCaseDetail(caseId)
  } finally {
    loading.value = false
  }
}

const loadFolderName = async () => {
  if (!detail.value.folderId) {
    folderName.value = ''
    return
  }
  const tree = await fetchFolderTree()
  folderName.value = resolveFolderPath(tree || [], detail.value.folderId)
}

const loadComments = async () => {
  comments.value = await fetchCaseComments(caseId)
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

const submitComment = async () => {
  if (!comment.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }
  submitting.value = true
  try {
    await createCaseComment(caseId, { content: comment.value })
    comment.value = ''
    ElMessage.success('评论成功')
    loadComments()
  } finally {
    submitting.value = false
  }
}

const openCommentDrawer = () => {
  commentDrawerVisible.value = true
  loadComments()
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

onMounted(() => {
  loadDetail().then(loadFolderName)
  loadComments()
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

.detail-card {
  border-radius: 12px;
  flex: 0 0 auto;
}

.case-desc :deep(.el-descriptions__table) {
  table-layout: fixed;
}

.case-desc :deep(.el-descriptions__label) {
  width: 120px;
  color: #64748b;
  font-weight: 600;
  font-size: 13px;
  letter-spacing: 0.2px;
}

.case-desc :deep(.el-descriptions__content) {
  color: #1f2937;
  font-size: 14px;
  line-height: 1.6;
}

:global(.theme-dark) .case-desc :deep(.el-descriptions__label) {
  color: #cbd5f5;
  font-weight: 600;
}

:global(.theme-dark) .case-desc :deep(.el-descriptions__content) {
  color: #e5e7eb;
  font-weight: 500;
}

:global(.theme-dark) .detail-card {
  background: #0f172a;
  border-color: #1f2937;
}

:global(.theme-dark) .case-desc :deep(.el-descriptions__table) {
  border-color: #1f2937;
}

:global(.theme-dark) .case-desc :deep(.el-descriptions__label),
:global(.theme-dark) .case-desc :deep(.el-descriptions__content) {
  background: #0f172a;
}

:global(.theme-dark) .case-desc :deep(.el-descriptions__content .ellipsis) {
  color: #e5e7eb;
}

.case-desc :deep(.el-descriptions__content .ellipsis) {
  font-weight: 600;
}

.comment-card {
  display: flex;
  flex-direction: column;
  flex: 1;
  min-height: 0;
}

.comment-entry {
  flex: 1;
  min-height: 0;
  border-radius: 12px;
  border: 1px solid #e2e8f0;
  background: linear-gradient(135deg, #f8fbff 0%, #f6f7ff 35%, #f8fafc 100%);
  position: relative;
  overflow: hidden;
  cursor: pointer;
  transition: box-shadow 0.2s ease, border-color 0.2s ease, transform 0.2s ease;
}

.comment-entry :deep(.el-card__body) {
  display: grid;
  grid-template-columns: 1fr 520px;
  grid-template-areas: "main preview";
  gap: 24px;
  align-items: stretch;
  height: 100%;
  padding: 20px 24px 20px;
}

.comment-entry:hover {
  border-color: #c7d2fe;
  box-shadow: 0 16px 30px rgba(15, 23, 42, 0.08);
  transform: translateY(-1px);
}

.comment-entry-bg {
  position: absolute;
  inset: 0;
  background:
    radial-gradient(circle at 20% 20%, rgba(59, 130, 246, 0.08), transparent 45%),
    radial-gradient(circle at 80% 30%, rgba(99, 102, 241, 0.08), transparent 40%);
  pointer-events: none;
}

.comment-entry-body {
  display: flex;
  flex-direction: column;
  gap: 6px;
  position: relative;
  z-index: 1;
}

.comment-entry-title {
  font-weight: 600;
  font-size: 16px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.comment-entry-sub {
  color: #64748b;
  font-size: 13px;
}

.comment-entry-count {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 28px;
  height: 22px;
  padding: 0 8px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 600;
  color: #1d4ed8;
  background: rgba(59, 130, 246, 0.12);
}

.comment-entry-btn {
  height: 36px;
  padding: 0 16px;
  font-weight: 600;
  position: relative;
  z-index: 1;
}

.comment-entry-main {
  display: flex;
  flex-direction: column;
  gap: 14px;
  align-items: flex-start;
  position: relative;
  z-index: 1;
  padding-top: 4px;
  text-align: left;
  grid-area: main;
}

.comment-entry-head {
  display: flex;
  align-items: flex-start;
}

.comment-entry-user {
  display: flex;
  align-items: center;
  gap: 10px;
}

.comment-entry-avatar {
  width: 36px;
  height: 36px;
  border-radius: 999px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  color: #1d4ed8;
  background: rgba(59, 130, 246, 0.12);
}

.comment-entry-user-name {
  font-weight: 600;
  color: #1f2937;
}

.comment-entry-user-account {
  font-size: 12px;
  color: #94a3b8;
}

.comment-entry-title {
  font-size: 18px;
  letter-spacing: 0.4px;
}

.comment-entry-sub {
  font-size: 13px;
  max-width: 520px;
}

.comment-entry-btn {
  height: 36px;
  padding: 0 18px;
}

.comment-entry-form {
  width: 100%;
  margin-top: 6px;
  display: flex;
  align-items: center;
  gap: 16px;
  flex-wrap: nowrap;
}

.comment-entry-form :deep(.el-form-item) {
  margin-bottom: 0;
  flex: 1 1 auto;
  min-width: 0;
  display: flex;
}

.comment-entry-form :deep(.el-form-item__content > .el-textarea) {
  width: 100%;
  flex: 1 1 auto;
}

.comment-entry-form :deep(.el-form-item__content) {
  width: 100%;
  flex: 1;
}

.comment-entry-form :deep(.el-textarea) {
  width: 100%;
  flex: 1;
}

.comment-entry-form :deep(.el-textarea__inner) {
  resize: none;
  height: 64px;
  width: 100%;
  font-size: 15px;
  border-radius: 12px;
  padding: 10px 44px 10px 14px;
  border: 1px solid #d8e0f0;
  background: rgba(255, 255, 255, 0.9);
  box-shadow: 0 6px 16px rgba(15, 23, 42, 0.08);
  transition: border-color 0.2s ease, box-shadow 0.2s ease, background 0.2s ease;
}

.comment-entry-form :deep(.el-textarea__inner:focus) {
  border-color: #7aa2ff;
  background: #ffffff;
  box-shadow: 0 0 0 4px rgba(122, 162, 255, 0.18);
}

.comment-entry-form :deep(.el-textarea__inner::placeholder) {
  color: #94a3b8;
}

.comment-entry-form .el-button {
  height: 44px;
  padding: 0 22px;
  font-size: 14px;
  border-radius: 12px;
  font-weight: 600;
}

.comment-entry-form .ghost-btn {
  background: #f8fafc;
  border-color: #e2e8f0;
  color: #475569;
}

.comment-entry-form .ghost-btn:hover {
  background: #f1f5f9;
  border-color: #cbd5f5;
}

.comment-input-wrap {
  position: relative;
  width: 100%;
}

.emoji-btn {
  position: absolute;
  right: 10px;
  top: 10px;
  width: 28px;
  height: 28px;
  border-radius: 8px;
  border: 1px solid #e2e8f0;
  background: #ffffff;
  cursor: pointer;
  font-size: 16px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  transition: box-shadow 0.2s ease, border-color 0.2s ease;
}

.emoji-btn:hover {
  border-color: #c7d2fe;
  box-shadow: 0 6px 16px rgba(15, 23, 42, 0.12);
}

:global(.emoji-popper) {
  padding: 10px;
  width: 300px;
  box-sizing: border-box;
}

:global(.emoji-popper .emoji-grid) {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 6px;
}

:global(.emoji-popper .emoji-item) {
  width: 100%;
  aspect-ratio: 1 / 1;
  border-radius: 6px;
  border: 1px solid transparent;
  background: #f8fafc;
  cursor: pointer;
  font-size: 16px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

:global(.emoji-popper .emoji-item:hover) {
  border-color: #c7d2fe;
  background: #eef2ff;
}

.comment-entry-form :deep(.el-textarea__inner) {
  resize: none;
}

.comment-entry-preview {
  background: rgba(255, 255, 255, 0.72);
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  padding: 14px 14px 10px;
  display: flex;
  flex-direction: column;
  gap: 10px;
  position: relative;
  z-index: 1;
  grid-area: preview;
  min-height: 0;
}

.preview-title {
  font-size: 13px;
  font-weight: 600;
  color: #475569;
}

.preview-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  overflow: auto;
  min-height: 0;
}

.preview-item {
  padding: 8px 10px;
  border-radius: 10px;
  background: #f8fafc;
  border: 1px solid #eef2f7;
}

.preview-meta {
  display: flex;
  justify-content: space-between;
  font-size: 11px;
  color: #94a3b8;
  margin-bottom: 4px;
  gap: 8px;
}

.preview-author {
  font-weight: 600;
  color: #64748b;
}

.preview-content {
  font-size: 12px;
  color: #334155;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.preview-empty {
  font-size: 12px;
  color: #94a3b8;
  padding: 8px 0;
}

@media (max-width: 1200px) {
  .comment-entry :deep(.el-card__body) {
    grid-template-columns: 1fr;
    grid-template-areas:
      "main"
      "preview";
  }
  .comment-entry-preview {
    max-width: 520px;
    width: 100%;
    margin: 0 auto;
  }
}

.comment-drawer :deep(.el-drawer__body) {
  padding: 18px 20px 20px;
  display: flex;
  flex-direction: column;
  height: 100%;
  background: linear-gradient(180deg, rgba(248, 250, 252, 0.9) 0%, #ffffff 60%);
}

.comment-panel {
  display: flex;
  flex-direction: column;
  gap: 14px;
  height: 100%;
}

.drawer-user {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 10px;
  border-radius: 12px;
  background: rgba(248, 250, 252, 0.9);
  border: 1px solid #eef2f7;
}

.drawer-user-info {
  display: flex;
  flex-direction: column;
}

.drawer-user-name {
  font-weight: 600;
  color: #1f2937;
}

.drawer-user-account {
  font-size: 12px;
  color: #94a3b8;
}

.comment-form {
  display: flex;
  align-items: center;
  gap: 12px;
}

.comment-form :deep(.el-form-item) {
  margin-bottom: 0;
  flex: 1 1 auto;
  min-width: 0;
  display: flex;
}

.comment-form :deep(.el-form-item__content) {
  width: 100%;
  flex: 1;
}

.comment-form :deep(.el-textarea__inner) {
  height: 56px;
  border-radius: 12px;
  padding: 10px 44px 10px 14px;
  border: 1px solid #d8e0f0;
  background: rgba(255, 255, 255, 0.95);
  box-shadow: 0 6px 16px rgba(15, 23, 42, 0.06);
  transition: border-color 0.2s ease, box-shadow 0.2s ease, background 0.2s ease;
}

.comment-form :deep(.el-textarea__inner:focus) {
  border-color: #7aa2ff;
  background: #ffffff;
  box-shadow: 0 0 0 4px rgba(122, 162, 255, 0.18);
}

.comment-form .el-button {
  height: 44px;
  padding: 0 22px;
  font-size: 14px;
}

.comment-panel :deep(.el-divider) {
  margin: 6px 0;
  border-top-color: #e6edf7;
}

.comment-panel .comment-item {
  background: #f8fafc;
  border: 1px solid #eef2f7;
}

.comment-panel .comment-meta {
  color: #94a3b8;
}

:global(.comment-drawer .el-drawer__header) {
  padding: 18px 20px 8px;
  margin-bottom: 0;
  border-bottom: 1px solid #eef2f7;
}

:global(.comment-drawer .el-drawer__title) {
  font-weight: 700;
  color: #1f2937;
  letter-spacing: 0.3px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.comment-btn {
  height: 34px;
  padding: 0 14px;
  font-weight: 600;
}

.title {
  font-weight: 600;
}

.section {
  margin-top: 12px;
}

.section-title {
  font-weight: 600;
  margin-bottom: 6px;
}

.section-body {
  background: #f8f9fb;
  padding: 10px 12px;
  border-radius: 8px;
}

:global(.theme-dark) .section-body {
  background: #0f172a;
  border: 1px solid #1f2937;
  color: #e5e7eb;
}

:global(.theme-dark) .section-title {
  color: #e5e7eb;
}

.clamp-text {
  color: #1f2937;
}

:global(.theme-dark) .clamp-text {
  color: #e5e7eb;
}

.clamp-text {
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
  word-break: break-word;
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
}

.rect-tooltip-content {
  padding: 8px 10px;
  font-size: 13px;
  color: #1f2937;
  white-space: normal;
  word-break: break-word;
}

.comment-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.comment-scroll {
  flex: 1;
  min-height: 0;
  overflow: auto;
  padding-right: 6px;
}

.comment-item {
  padding: 12px;
  background: #f8f9fb;
  border-radius: 8px;
}

.comment-meta {
  display: flex;
  justify-content: space-between;
  color: #8c95a5;
  font-size: 12px;
  margin-bottom: 6px;
}

.comment-content {
  font-size: 14px;
}

.ellipsis {
  display: inline-block;
  max-width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  vertical-align: bottom;
}

.back-btn {
  min-width: 88px;
  height: 34px;
  padding: 0 18px;
  font-weight: 600;
}

.priority-tag {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border: none;
  font-weight: 600;
  font-size: 12px;
  padding: 0 10px;
  height: 22px;
  line-height: 22px;
  border-radius: 6px;
}

.case-type {
  font-weight: 600;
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
</style>
