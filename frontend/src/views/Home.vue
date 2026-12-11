<template>
  <div class="home">
    <div class="summary-grid">
      <div class="summary-card">
        <div class="card-label">
          <span class="label-icon icon-case">
            <el-icon><Document /></el-icon>
          </span>
          用例总数
        </div>
        <div class="card-value">{{ caseCount }}</div>
        <div class="card-sub">最近30天新增 {{ recentNew }}</div>
      </div>
      <div class="summary-card">
        <div class="card-label">
          <span class="label-icon icon-plan">
            <el-icon><Flag /></el-icon>
          </span>
          测试计划
        </div>
        <div class="card-value">{{ planCount }}</div>
        <div class="card-sub">进行中 {{ activePlanCount }}</div>
      </div>
      <div class="summary-card">
        <div class="card-label">
          <span class="label-icon icon-user">
            <el-icon><UserFilled /></el-icon>
          </span>
          人员数量
        </div>
        <div class="card-value">{{ userCount }}</div>
        <div class="card-sub">含禁用 {{ disabledUserCount }}</div>
      </div>
    </div>

    <div class="chart-grid">
      <el-card shadow="never" class="chart-card trend-card">
        <template #header>
          <div class="chart-title">
            <span class="title-icon icon-trend">
              <el-icon><TrendCharts /></el-icon>
            </span>
            最近30天用例新增趋势
          </div>
        </template>
        <div class="line-chart">
          <svg :width="lineWidth.value" :height="lineHeight">
            <polyline
              :points="linePoints"
              fill="none"
              stroke="#3b82f6"
              stroke-width="3"
              stroke-linecap="round"
              stroke-linejoin="round"
            />
            <g v-for="(point, index) in linePointList" :key="index">
              <circle :cx="point.x" :cy="point.y" r="3" fill="#3b82f6" />
            </g>
          </svg>
          <div class="line-axis">
            <span v-for="item in dailyLabels" :key="item">{{ item }}</span>
          </div>
        </div>
      </el-card>

      <el-card shadow="never" class="chart-card">
        <template #header>
          <div class="chart-title">
            <span class="title-icon icon-type">
              <el-icon><PieChart /></el-icon>
            </span>
            用例类型占比
          </div>
        </template>
        <div class="donut">
          <svg :width="donutSize" :height="donutSize" :viewBox="`0 0 ${donutSize} ${donutSize}`">
            <circle
              class="donut-bg"
              :cx="center"
              :cy="center"
              :r="radius"
              fill="transparent"
              stroke="#eef2f7"
              stroke-width="12"
            />
            <circle
              v-for="segment in donutSegments"
              :key="segment.type"
              :cx="center"
              :cy="center"
              :r="radius"
              fill="transparent"
              stroke-width="12"
              stroke-linecap="round"
              :stroke="segment.color"
              :stroke-dasharray="segment.dashArray"
              :stroke-dashoffset="segment.dashOffset"
              class="donut-seg"
            />
          </svg>
          <div class="donut-center">
            <div class="donut-total">{{ caseCount }}</div>
            <div class="donut-label">用例</div>
          </div>
        </div>
        <div class="donut-legend">
          <div v-for="segment in donutSegments" :key="segment.type" class="legend-item">
            <span class="legend-color" :style="{ background: segment.color }" />
            <span class="legend-text">{{ segment.type }}</span>
            <span class="legend-value">{{ segment.count }}</span>
          </div>
        </div>
      </el-card>
    </div>

    <el-card shadow="never" class="chart-card status-card">
      <template #header>
        <div class="chart-title">
          <span class="title-icon icon-status">
            <el-icon><DataLine /></el-icon>
          </span>
          测试计划状态分布
        </div>
      </template>
      <div class="status-viz">
        <div class="status-stack">
          <div
            v-for="segment in statusSegments"
            :key="segment.key"
            class="status-seg-wrap"
            :class="{ empty: segment.count === 0 }"
            :style="{ width: `${segment.percent}%` }"
          >
            <span class="status-seg" :style="{ background: segment.color }" />
            <div class="seg-tooltip">
              {{ segment.label }}：{{ segment.count }}（{{ segment.percent }}%）
            </div>
          </div>
        </div>
        <div class="status-metrics">
          <div v-for="segment in statusSegments" :key="segment.key" class="metric-card">
            <span class="metric-dot" :style="{ background: segment.color }" />
            <div class="metric-name">{{ segment.label }}</div>
            <div class="metric-value">{{ segment.count }}</div>
            <div class="metric-percent">{{ segment.percent }}%</div>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { fetchCases, fetchPlans, fetchUsersManage } from '../api'
import {
  DataLine,
  Document,
  Flag,
  PieChart,
  TrendCharts,
  UserFilled
} from '@element-plus/icons-vue'

const caseCount = ref(0)
const planCount = ref(0)
const activePlanCount = ref(0)
const userCount = ref(0)
const disabledUserCount = ref(0)

const lineWidth = 520
const lineHeight = 180

const donutSize = 200
const center = donutSize / 2
const radius = 70
const circumference = 2 * Math.PI * radius

const dailyCounts = ref([])
const dailyLabels = ref([])
const typeCounts = ref([])
const planStatusCounts = ref({})

const recentNew = computed(() => dailyCounts.value.reduce((sum, item) => sum + item, 0))

const linePointList = computed(() => {
  const data = dailyCounts.value
  const labels = dailyLabels.value
  const max = Math.max(...data, 1)
  
  // 设置最小节点间距为 35px（稍微增大间距）
  const minGap = 35
  const requiredWidth = data.length * minGap
  
  // 使用所需宽度和容器宽度的较大值
  const width = Math.max(lineWidth.value || 520, requiredWidth)
  
  // 确保数据点数量与标签数量一致
  if (data.length !== labels.length) {
    console.error('数据点数量与标签数量不一致:', data.length, labels.length)
    return []
  }
  
  // 每个数据点位于对应日期标签的正中心
  return data.map((value, index) => {
    const x = (width / data.length) * (index + 0.5)
    const y = lineHeight - 24 - (value / max) * (lineHeight - 24) + 12
    return { x, y }
  })
})

const linePoints = computed(() => linePointList.value.map((p) => `${p.x},${p.y}`).join(' '))

const donutSegments = computed(() => {
  const total = typeCounts.value.reduce((sum, item) => sum + item.count, 0)
  let offset = 0
  return typeCounts.value.map((item) => {
    const ratio = total ? item.count / total : 0
    const dash = `${ratio * circumference} ${circumference}`
    const segment = {
      ...item,
      dashArray: dash,
      dashOffset: -offset
    }
    offset += ratio * circumference
    return segment
  })
})

const totalPlanStatus = computed(() =>
  Object.values(planStatusCounts.value).reduce((sum, item) => sum + item, 0)
)

const statusSegments = computed(() => {
  const total = totalPlanStatus.value
  const items = [
    { key: '未开始', label: '未开始', color: '#94a3b8' },
    { key: '进行中', label: '进行中', color: '#3b82f6' },
    { key: '已完成', label: '已完成', color: '#22c55e' }
  ]
  return items.map((item) => {
    const count = planStatusCounts.value[item.key] || 0
    const percent = total ? Math.round((count / total) * 100) : 0
    return { ...item, count, percent }
  })
})

const buildLastDays = (days) => {
  const result = []
  const labels = []
  const now = new Date()
  for (let i = days - 1; i >= 0; i -= 1) {
    const date = new Date(now)
    date.setDate(now.getDate() - i)
    const label = `${date.getMonth() + 1}/${date.getDate()}`
    labels.push(label)
    result.push({ date: date.toISOString().slice(0, 10), count: 0 })
  }
  return { result, labels }
}

const loadDashboard = async () => {
  const [caseData, planData, userData] = await Promise.all([
    fetchCases({ page: 1, size: 1000 }),
    fetchPlans({ page: 1, size: 1000 }),
    fetchUsersManage({ page: 1, size: 1000 })
  ])

  const cases = caseData.list || []
  caseCount.value = caseData.total || cases.length

  const plans = planData.list || []
  planCount.value = planData.total || plans.length
  activePlanCount.value = plans.filter((item) => item.status === '进行中').length
  planStatusCounts.value = plans.reduce((acc, item) => {
    const key = item.status || '未开始'
    acc[key] = (acc[key] || 0) + 1
    return acc
  }, {})

  const users = userData?.items || []
  userCount.value = userData?.total ?? users.length
  disabledUserCount.value = users.filter((item) => item.status === 'DISABLED').length

  const typeMap = new Map()
  cases.forEach((item) => {
    const key = item.type || '未分类'
    typeMap.set(key, (typeMap.get(key) || 0) + 1)
  })
  typeCounts.value = Array.from(typeMap.entries()).map(([type, count], index) => {
    const colors = ['#3b82f6', '#22c55e', '#f59e0b', '#ef4444', '#8b5cf6', '#14b8a6']
    return { type, count, color: colors[index % colors.length] }
  })

  const { result, labels } = buildLastDays(30)
  const dayMap = new Map(result.map((item) => [item.date, 0]))
  cases.forEach((item) => {
    if (!item.createdTime) return
    const date = item.createdTime.slice(0, 10)
    if (dayMap.has(date)) {
      dayMap.set(date, dayMap.get(date) + 1)
    }
  })
  dailyCounts.value = result.map((item) => dayMap.get(item.date) || 0)
  dailyLabels.value = labels
}

onMounted(() => {
  loadDashboard()
})
</script>

<style scoped>
.home {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.summary-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
}

.summary-card {
  background: #ffffff;
  border-radius: 14px;
  padding: 14px 18px;
  box-shadow: 0 10px 30px rgba(20, 43, 90, 0.06);
}

.card-label {
  color: #6b7280;
  font-size: 13px;
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.label-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 26px;
  height: 26px;
  border-radius: 8px;
  font-size: 14px;
  color: #1f2937;
  background: #eef2ff;
}

.label-icon.icon-case {
  background: linear-gradient(135deg, #dbeafe, #eff6ff);
  color: #1d4ed8;
}

.label-icon.icon-plan {
  background: linear-gradient(135deg, #dcfce7, #f0fdf4);
  color: #15803d;
}

.label-icon.icon-user {
  background: linear-gradient(135deg, #ffe4e6, #fff1f2);
  color: #be123c;
}

.card-value {
  font-size: 26px;
  font-weight: 700;
  margin: 8px 0;
  color: #111827;
}

.card-sub {
  color: #9ca3af;
  font-size: 12px;
}

.chart-grid {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 12px;
}

.chart-card {
  border-radius: 14px;
}

.trend-card :deep(.el-card__body) {
  padding-bottom: 10px;
}

.chart-title {
  font-weight: 600;
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.title-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 24px;
  height: 24px;
  border-radius: 8px;
  font-size: 13px;
  background: #eef2ff;
  color: #4338ca;
}

.title-icon.icon-trend {
  background: linear-gradient(135deg, #e0f2fe, #f0f9ff);
  color: #0369a1;
}

.title-icon.icon-type {
  background: linear-gradient(135deg, #fef9c3, #fefce8);
  color: #a16207;
}

.title-icon.icon-status {
  background: linear-gradient(135deg, #ede9fe, #f5f3ff);
  color: #6d28d9;
}

.status-card :deep(.el-card__body) {
  display: flex;
  flex-direction: column;
}

.status-viz {
  display: flex;
  flex-direction: column;
  gap: 8px;
  min-height: 132px;
  justify-content: center;
}

.status-stack {
  display: flex;
  height: 12px;
  border-radius: 999px;
  overflow: hidden;
  background: #eef2f7;
}

.status-seg-wrap {
  position: relative;
  height: 100%;
}

.status-seg-wrap.empty {
  width: 0;
}

.status-seg {
  display: block;
  height: 100%;
  width: 100%;
}

.seg-tooltip {
  position: absolute;
  left: 50%;
  bottom: calc(100% + 8px);
  transform: translateX(-50%);
  background: #111827;
  color: #ffffff;
  font-size: 12px;
  padding: 6px 10px;
  border-radius: 6px;
  white-space: nowrap;
  opacity: 0;
  pointer-events: none;
  transition: opacity 0.2s ease, transform 0.2s ease;
  box-shadow: 0 10px 20px rgba(15, 23, 42, 0.18);
}

.seg-tooltip::after {
  content: "";
  position: absolute;
  left: 50%;
  top: 100%;
  transform: translateX(-50%);
  border-width: 6px;
  border-style: solid;
  border-color: #111827 transparent transparent transparent;
}

.status-seg-wrap:hover .seg-tooltip {
  opacity: 1;
  transform: translateX(-50%) translateY(-2px);
}

.status-metrics {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 8px;
}

.metric-card {
  position: relative;
  padding: 8px 10px 8px 30px;
  border-radius: 10px;
  background: #f8fafc;
  border: 1px solid #eef2f7;
  display: grid;
  gap: 3px;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.metric-dot {
  position: absolute;
  left: 10px;
  top: 12px;
  width: 9px;
  height: 9px;
  border-radius: 4px;
}

.metric-name {
  font-size: 12px;
  color: #6b7280;
}

.metric-value {
  font-size: 15px;
  font-weight: 700;
  color: #111827;
}

.metric-percent {
  font-size: 11px;
  color: #94a3b8;
}

.metric-card:hover {
  transform: translateY(-1px);
  box-shadow: 0 10px 18px rgba(15, 23, 42, 0.08);
}

.line-chart {
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding: 16px 0 0;
}

.line-axis {
  display: grid;
  grid-template-columns: repeat(30, 1fr);
  color: #9ca3af;
  font-size: 12px;
  width: 100%;
}

.line-axis span {
  display: inline-flex;
  justify-content: center;
  text-align: center;
  min-width: 28px;
}

.donut {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 6px 0 10px;
}

.donut-center {
  position: absolute;
  text-align: center;
  z-index: 1;
}

.donut-total {
  font-size: 22px;
  font-weight: 700;
  color: #111827;
}

.donut-label {
  font-size: 12px;
  color: #9ca3af;
}

.donut-seg {
  transform: rotate(-90deg);
  transform-origin: center;
}

.donut-legend {
  display: grid;
  gap: 8px;
}

.legend-item {
  display: grid;
  grid-template-columns: 12px 1fr auto;
  gap: 8px;
  align-items: center;
  font-size: 12px;
  color: #4b5563;
}

.legend-color {
  width: 12px;
  height: 12px;
  border-radius: 4px;
}

.legend-value {
  color: #111827;
}

:global(.theme-dark) .chart-card .donut-total {
  color: #f8fafc;
}

:global(.theme-dark) .chart-card .donut-label {
  color: #94a3b8;
}

:global(.theme-dark) .chart-card .legend-item {
  color: #cbd5f5;
}

:global(.theme-dark) .chart-card .legend-value {
  color: #e5e7eb;
}

:global(.theme-dark) .chart-title {
  color: #e5e7eb;
}

.status-wrap {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.status-bar-lg {
  display: flex;
  width: 100%;
  height: 12px;
  border-radius: 999px;
  overflow: hidden;
  background: #eef2f7;
}

.status-seg {
  display: inline-block;
  height: 100%;
}

.status-seg.start,
.legend-color.start {
  background: #94a3b8;
}

.status-seg.running,
.legend-color.running {
  background: #3b82f6;
}

.status-seg.done,
.legend-color.done {
  background: #22c55e;
}

.status-legend {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
}

.legend-color.start,
.legend-color.running,
.legend-color.done {
  width: 12px;
  height: 12px;
  border-radius: 4px;
}

@media (max-width: 1200px) {
  .summary-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .chart-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .summary-grid {
    grid-template-columns: 1fr;
  }
}
</style>
