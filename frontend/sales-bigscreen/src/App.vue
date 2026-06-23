<template>
  <main class="screen-shell">
    <header class="screen-header">
      <div>
        <p class="eyebrow">XJ-SPM Sales Command Center</p>
        <h1>董事长经营大屏</h1>
      </div>
      <div class="header-meta">
        <div class="data-mode" :class="{ mock: isMockData }">
          <span>{{ dataModeText }}</span>
          <small v-if="isMockData">{{ mockReasonText }}</small>
        </div>
        <span>{{ currentDate }}</span>
        <strong>{{ displayTime }}</strong>
      </div>
    </header>

    <section class="kpi-strip" aria-label="经营总览">
      <article class="kpi-item">
        <span>销售额</span>
        <strong>{{ formatCurrency(overview.salesAmount) }}</strong>
        <em>实时累计</em>
      </article>
      <article class="kpi-item">
        <span>目标达成率</span>
        <strong>{{ formatRate(overview.targetRate) }}</strong>
        <em>月度目标</em>
      </article>
      <article class="kpi-item">
        <span>事业部</span>
        <strong>{{ overview.divisionCount }}</strong>
        <em>经营单元</em>
      </article>
      <article class="kpi-item alert">
        <span>风险预警</span>
        <strong>{{ overview.riskCount }}</strong>
        <em>待跟进</em>
      </article>
    </section>

    <section class="dashboard-grid">
      <section class="panel wide-panel">
        <div class="panel-head">
          <h2>销售趋势</h2>
          <span>最近 7 日</span>
        </div>
        <div ref="trendChartRef" class="chart"></div>
      </section>

      <section class="panel">
        <div class="panel-head">
          <h2>事业部达成</h2>
          <span>Top 6</span>
        </div>
        <div ref="divisionChartRef" class="chart"></div>
      </section>

      <section class="command-panel">
        <div class="command-ring">
          <span>{{ formatRate(overview.targetRate) }}</span>
          <small>目标达成</small>
        </div>
        <div class="command-copy">
          <h2>经营态势</h2>
          <p>{{ operationPostureText }}</p>
        </div>
      </section>

      <section class="panel">
        <div class="panel-head">
          <h2>风险预警</h2>
          <span>{{ risks.length }} 条</span>
        </div>
        <ul class="risk-list">
          <li v-for="risk in risks" :key="`${risk.riskType}-${risk.title}`">
            <b :class="riskClass(risk.riskLevel)">{{ riskLevelText(risk.riskLevel) }}</b>
            <div>
              <span>{{ risk.riskType }}</span>
              <p>{{ risk.title }}</p>
            </div>
          </li>
        </ul>
      </section>

      <section class="panel">
        <div class="panel-head">
          <h2>项目进度</h2>
          <span>重点项目</span>
        </div>
        <div ref="projectChartRef" class="chart"></div>
      </section>
    </section>

    <footer class="screen-footer">
      <span>数据来源: sales-dashboard-service / {{ dataModeText }}</span>
      <span>最近刷新: {{ overview.updatedAt || displayTime }}</span>
    </footer>
  </main>
</template>

<script setup lang="ts">
import * as echarts from 'echarts'
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import {
  type ChairmanSalesOverview,
  type RiskWarning,
  fetchChairmanOverview,
  fetchRiskWarnings
} from './api/dashboard'

const overview = ref<ChairmanSalesOverview>({
  salesAmount: 0,
  targetRate: 0,
  divisionCount: 0,
  riskCount: 0,
  updatedAt: '',
  mock: true,
  mockReason: '正在加载数据，尚未完成真实服务联调确认',
  dataMode: 'EXPLICIT_MOCK'
})
const risks = ref<RiskWarning[]>([])
const now = ref(new Date())
const trendChartRef = ref<HTMLElement | null>(null)
const divisionChartRef = ref<HTMLElement | null>(null)
const projectChartRef = ref<HTMLElement | null>(null)

let timer: number | undefined
let clockTimer: number | undefined
let trendChart: echarts.ECharts | undefined
let divisionChart: echarts.ECharts | undefined
let projectChart: echarts.ECharts | undefined

const currentDate = computed(() => {
  return now.value.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    weekday: 'short'
  })
})

const displayTime = computed(() => {
  return now.value.toLocaleTimeString('zh-CN', {
    hour12: false,
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
})

const isMockData = computed(() => {
  return overview.value.mock === true
    || overview.value.dataMode === 'EXPLICIT_MOCK'
    || risks.value.some((risk) => risk.mock === true || risk.dataMode === 'EXPLICIT_MOCK')
})

const dataModeText = computed(() => {
  return isMockData.value ? '显式Mock' : '真实数据'
})

const mockReasonText = computed(() => {
  if (!isMockData.value) {
    return ''
  }
  return overview.value.mockReason
    || risks.value.find((risk) => risk.mockReason)?.mockReason
    || '当前存在隔离Mock数据，待真实服务联调'
})

const operationPostureText = computed(() => {
  if (isMockData.value) {
    return '当前为显式Mock态势展示，真实经营结论待接入 dashboard、SFA、财务数据后生成。'
  }
  return '销售额保持增长，风险中心已聚合目标达成、过程执行和重点项目三类预警。'
})

onMounted(async () => {
  await loadData()
  await nextTick()
  renderCharts()
  window.addEventListener('resize', resizeCharts)
  timer = window.setInterval(loadData, 60000)
  clockTimer = window.setInterval(() => {
    now.value = new Date()
  }, 1000)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resizeCharts)
  window.clearInterval(timer)
  window.clearInterval(clockTimer)
  trendChart?.dispose()
  divisionChart?.dispose()
  projectChart?.dispose()
})

async function loadData() {
  const [overviewData, riskData] = await Promise.all([
    fetchChairmanOverview(),
    fetchRiskWarnings()
  ])
  overview.value = overviewData
  risks.value = riskData
  if (trendChart) {
    renderCharts()
  }
}

function renderCharts() {
  trendChart = ensureChart(trendChartRef.value, trendChart)
  divisionChart = ensureChart(divisionChartRef.value, divisionChart)
  projectChart = ensureChart(projectChartRef.value, projectChart)

  trendChart?.setOption({
    color: ['#39d98a', '#f6c85f'],
    grid: { left: 42, right: 20, top: 38, bottom: 30 },
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: ['06-13', '06-14', '06-15', '06-16', '06-17', '06-18', '06-19'],
      axisLine: { lineStyle: { color: '#48606b' } },
      axisLabel: { color: '#a8bac4' }
    },
    yAxis: {
      type: 'value',
      axisLabel: { color: '#a8bac4' },
      splitLine: { lineStyle: { color: 'rgba(123, 146, 159, 0.18)' } }
    },
    series: [
      {
        name: '销售额',
        type: 'line',
        smooth: true,
        symbolSize: 8,
        areaStyle: { opacity: 0.18 },
        data: [142, 156, 151, 168, 176, 184, Math.max(188, Math.round(overview.value.salesAmount / 80000))]
      },
      {
        name: '目标线',
        type: 'line',
        smooth: true,
        symbol: 'none',
        data: [150, 158, 165, 172, 178, 186, 192]
      }
    ]
  })

  divisionChart?.setOption({
    color: ['#4cc9f0'],
    grid: { left: 46, right: 16, top: 24, bottom: 24 },
    xAxis: {
      type: 'value',
      max: 120,
      axisLabel: { color: '#a8bac4' },
      splitLine: { lineStyle: { color: 'rgba(123, 146, 159, 0.18)' } }
    },
    yAxis: {
      type: 'category',
      data: ['事业六部', '事业五部', '事业四部', '事业三部', '事业二部', '事业一部'],
      axisLabel: { color: '#d5e7ef' },
      axisLine: { show: false },
      axisTick: { show: false }
    },
    series: [{
      type: 'bar',
      barWidth: 12,
      data: [91, 84, 88, 95, 76, Math.round(overview.value.targetRate || 86)],
      itemStyle: { borderRadius: [0, 8, 8, 0] }
    }]
  })

  projectChart?.setOption({
    color: ['#39d98a', '#ff8a5b', '#4cc9f0'],
    tooltip: { trigger: 'item' },
    series: [{
      type: 'pie',
      radius: ['52%', '72%'],
      avoidLabelOverlap: true,
      label: { color: '#d5e7ef' },
      data: [
        { value: 58, name: '正常推进' },
        { value: 18, name: '存在风险' },
        { value: 24, name: '待确认' }
      ]
    }]
  })
}

function ensureChart(element: HTMLElement | null, chart: echarts.ECharts | undefined) {
  if (!element) {
    return chart
  }
  return chart || echarts.init(element)
}

function resizeCharts() {
  trendChart?.resize()
  divisionChart?.resize()
  projectChart?.resize()
}

function formatCurrency(value: number) {
  if (value >= 10000) {
    return `${(value / 10000).toFixed(1)}万`
  }
  return value.toLocaleString('zh-CN')
}

function formatRate(value: number) {
  return `${Number(value || 0).toFixed(1)}%`
}

function riskLevelText(level: string) {
  const map: Record<string, string> = {
    HIGH: '高',
    MEDIUM: '中',
    LOW: '低'
  }
  return map[level] || level || '中'
}

function riskClass(level: string) {
  return {
    'risk-high': level === 'HIGH',
    'risk-medium': level === 'MEDIUM',
    'risk-low': level === 'LOW'
  }
}
</script>
