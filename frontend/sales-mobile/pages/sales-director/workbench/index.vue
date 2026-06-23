<template>
  <view class="page home-page">
    <view class="home-header">
      <view class="header-bar">
        <view>
          <text class="header-title">销售过程管理</text>
          <text class="header-subtitle">销售执行工作台</text>
        </view>
        <view class="header-actions">
          <view class="header-action" @click="loadDashboard">↻</view>
          <view class="header-action">▦</view>
        </view>
      </view>

      <view class="user-row">
        <view class="avatar">{{ userInitial }}</view>
        <view class="user-info">
          <view class="user-name-row">
            <text class="user-name">{{ userName }}</text>
            <text class="role-tag">销售主任</text>
          </view>
          <text class="user-meta">{{ organizationText }}</text>
        </view>
      </view>
    </view>

    <view class="home-content">
      <view class="card score-card">
        <view>
          <text class="score-label">综合执行评分</text>
          <view class="score-line">
            <text class="score-value">{{ scoreText }}</text>
            <text class="score-unit">分</text>
          </view>
        </view>
        <view class="score-divider"></view>
        <view class="score-summary">
          <text>本月目标 {{ targets.length }} 项</text>
          <text>待审核 {{ totalPendingCount }} 项</text>
        </view>
        <view class="calendar-badge">今</view>
      </view>

      <view v-if="errorMessage" class="card state-card">
        <text class="list-title">工作台加载失败</text>
        <text class="list-desc">{{ errorMessage }}</text>
        <button class="ghost-button retry-button" @click="loadDashboard">重试</button>
      </view>

      <view class="section-heading">
        <text class="section-heading__title">目标看板</text>
        <text class="section-heading__link" @click="goToTargets">查看全部 ›</text>
      </view>
      <view class="card goal-card">
        <view class="goal-overview">
          <view class="progress-ring" :style="progressRingStyle">
            <view class="progress-ring__inner">
              <text class="progress-ring__value">{{ averageRate }}</text>
              <text class="progress-ring__label">销售达成率</text>
            </view>
          </view>
          <view class="goal-numbers">
            <text class="goal-label">销售目标</text>
            <text class="goal-total">{{ formatNumber(totalTargetValue) }}<text class="goal-unit"> {{ targetUnit }}</text></text>
            <view class="goal-detail-row">
              <view>
                <text class="goal-label">已完成</text>
                <text class="goal-detail-value">{{ formatNumber(totalActualValue) }}</text>
              </view>
              <view>
                <text class="goal-label">差额</text>
                <text class="goal-detail-value">{{ formatNumber(targetGap) }}</text>
              </view>
            </view>
          </view>
        </view>

        <view v-if="goalCards.length" class="goal-projects">
          <view v-for="item in goalCards" :key="item.id" class="goal-project" @click="goToTargets">
            <text class="goal-project__name">{{ item.indicatorName || '月度目标' }}</text>
            <text class="goal-project__rate">{{ percentText(item.achievementRate) }}</text>
            <view class="mini-progress">
              <view class="mini-progress__bar" :style="{ width: progressWidth(item.achievementRate) }"></view>
            </view>
            <text class="goal-project__meta">目标 {{ formatNumber(item.targetValue) }}{{ item.unit || '' }}</text>
          </view>
        </view>
        <view v-else class="empty-tip">本月暂无目标数据</view>
      </view>

      <view class="section-heading">
        <view class="section-title-row">
          <text class="section-heading__title">待办中心</text>
          <text v-if="totalPendingCount" class="todo-count">{{ totalPendingCount }}项</text>
        </view>
        <text class="section-heading__link" @click="goToPlans">全部待办 ›</text>
      </view>
      <view class="card todo-card">
        <view class="todo-item" @click="goToPlans">
          <view class="todo-icon todo-icon--blue">计</view>
          <view class="todo-content">
            <text class="todo-title">工作计划待审核</text>
            <text class="todo-desc">已提交，等待经理审核</text>
          </view>
          <text class="todo-status">{{ pendingPlanCount }}项 ›</text>
        </view>
        <view class="todo-item" @click="goToResults">
          <view class="todo-icon todo-icon--orange">果</view>
          <view class="todo-content">
            <text class="todo-title">工作结果待审核</text>
            <text class="todo-desc">已提交，等待经理审核</text>
          </view>
          <text class="todo-status">{{ pendingResultCount }}项 ›</text>
        </view>
        <view class="todo-item" @click="goToTargets">
          <view class="todo-icon todo-icon--purple">目</view>
          <view class="todo-content">
            <text class="todo-title">目标进度关注</text>
            <text class="todo-desc">查看本月目标达成情况</text>
          </view>
          <text class="todo-status todo-status--muted">查看 ›</text>
        </view>
      </view>

      <view class="ai-card home-ai-card">
        <view class="ai-title-row">
          <text class="ai-card__title">AI工作助手</text>
          <text class="ai-tag">智能建议</text>
        </view>
        <view class="ai-content">
          <view class="ai-avatar">AI</view>
          <view class="ai-message">
            <text class="ai-card__body">{{ aiSuggestion }}</text>
          </view>
        </view>
        <view class="ai-actions">
          <button class="ai-button" @click="goToTargets">查看目标</button>
          <button class="ai-button" @click="goToPlans">生成计划</button>
          <button class="ai-button" @click="goToReport">查看日报</button>
        </view>
      </view>

      <view class="section-heading">
        <text class="section-heading__title">本周表现</text>
        <text class="section-heading__link" @click="goToScore">查看评分 ›</text>
      </view>
      <view class="week-grid">
        <view class="week-item">
          <text class="week-value">{{ plans.length }}</text>
          <text class="week-label">计划数量</text>
        </view>
        <view class="week-item">
          <text class="week-value">{{ results.length }}</text>
          <text class="week-label">结果数量</text>
        </view>
        <view class="week-item">
          <text class="week-value">{{ averageRate }}</text>
          <text class="week-label">目标达成</text>
        </view>
        <view class="week-item">
          <text class="week-value">{{ pointSummary.totalPoints || 0 }}</text>
          <text class="week-label">当前积分</text>
        </view>
      </view>

      <view class="section-heading">
        <text class="section-heading__title">快捷入口</text>
      </view>
      <view class="quick-grid">
        <button class="quick-entry" @click="goToPlans">
          <text class="quick-icon quick-icon--blue">计</text>
          <text class="quick-label">填工作计划</text>
        </button>
        <button class="quick-entry" @click="goToResults">
          <text class="quick-icon quick-icon--violet">果</text>
          <text class="quick-label">写工作结果</text>
        </button>
        <button class="quick-entry" @click="goToReport">
          <text class="quick-icon quick-icon--green">日</text>
          <text class="quick-label">填写日报</text>
        </button>
        <button class="quick-entry" @click="goToWeekly">
          <text class="quick-icon quick-icon--orange">周</text>
          <text class="quick-label">填写周报</text>
        </button>
        <button class="quick-entry" @click="goToTargets">
          <text class="quick-icon quick-icon--green">目</text>
          <text class="quick-label">我的目标</text>
        </button>
        <button class="quick-entry" @click="goToEvaluation">
          <text class="quick-icon quick-icon--orange">评</text>
          <text class="quick-label">我的评价</text>
        </button>
        <button class="quick-entry" @click="goToScore">
          <text class="quick-icon quick-icon--purple">分</text>
          <text class="quick-label">我的评分</text>
        </button>
      </view>
    </view>
  </view>
</template>

<script>
import { fetchPointSummary } from '../../../api/evaluation'
import { fetchSalesDirectorDashboard, fetchMyWorkPlans, fetchMyWorkResults } from '../../../api/process'
import { fetchMyMonthlyTargets } from '../../../api/target'
import { getCurrentUserCache } from '../../../utils/token'

export default {
  name: 'SalesDirectorWorkbenchPage',
  data() {
    return {
      errorMessage: '',
      targets: [],
      plans: [],
      results: [],
      pointSummary: {},
      dashboard: {}
    }
  },
  computed: {
    currentUser() {
      return getCurrentUserCache() || {}
    },
    userName() {
      return this.currentUser.username || this.currentUser.employeeName || this.currentUser.employeeNo || '销售主任'
    },
    userInitial() {
      return this.userName.slice(0, 1)
    },
    organizationText() {
      const office = this.currentUser.officeName || (this.currentUser.officeId ? `办事处 ${this.currentUser.officeId}` : '')
      const division = this.currentUser.divisionName || (this.currentUser.divisionId ? `事业部 ${this.currentUser.divisionId}` : '')
      return [office, division].filter(Boolean).join(' · ') || `工号 ${this.currentUser.employeeNo || '-'}`
    },
    averageRateValue() {
      if (this.dashboard.targetRate !== null && this.dashboard.targetRate !== undefined) {
        return this.rateNumber(this.dashboard.targetRate)
      }
      if (!this.targets.length) {
        return 0
      }
      const total = this.targets.reduce((sum, item) => sum + this.rateNumber(item.achievementRate), 0)
      return total / this.targets.length
    },
    averageRate() {
      return `${this.averageRateValue.toFixed(1)}%`
    },
    progressRingStyle() {
      const rate = Math.max(0, Math.min(100, this.averageRateValue))
      return { background: `conic-gradient(#4b3cff 0 ${rate}%, #e8ecff ${rate}% 100%)` }
    },
    totalTargetValue() {
      return this.targets.reduce((sum, item) => sum + this.numberValue(item.targetValue), 0)
    },
    totalActualValue() {
      return this.targets.reduce((sum, item) => sum + this.numberValue(item.actualValue), 0)
    },
    targetGap() {
      return Math.max(0, this.totalTargetValue - this.totalActualValue)
    },
    targetUnit() {
      const units = [...new Set(this.targets.map((item) => item.unit).filter(Boolean))]
      return units.length === 1 ? units[0] : ''
    },
    goalCards() {
      return this.targets.slice(0, 2)
    },
    scoreText() {
      const score = this.dashboard.score !== null && this.dashboard.score !== undefined
        ? this.dashboard.score
        : this.pointSummary.totalPoints
      return this.formatNumber(score || 0)
    },
    pendingPlanCount() {
      return this.plans.filter((item) => item.planStatus === 'PENDING').length
    },
    pendingResultCount() {
      return this.results.filter((item) => item.auditStatus === 'PENDING').length
    },
    totalPendingCount() {
      return this.pendingPlanCount + this.pendingResultCount
    },
    aiSuggestion() {
      if (this.dashboard.aiSuggestion) {
        return this.dashboard.aiSuggestion
      }
      return this.averageRateValue < 80
        ? '当前目标达成率低于80%，建议优先推进重点客户与关键工作计划。'
        : '当前过程表现稳定，建议持续跟进重点项目并及时提交工作结果。'
    }
  },
  onLoad() {
    this.loadDashboard()
  },
  methods: {
    async loadDashboard() {
      this.errorMessage = ''
      try {
        const dashboardRequest = fetchSalesDirectorDashboard().catch(() => ({}))
        const [targets, plans, results, summary, dashboard] = await Promise.all([
          fetchMyMonthlyTargets(),
          fetchMyWorkPlans(),
          fetchMyWorkResults(),
          fetchPointSummary(),
          dashboardRequest
        ])
        this.targets = Array.isArray(targets) ? targets : []
        this.plans = Array.isArray(plans) ? plans : []
        this.results = Array.isArray(results) ? results : []
        this.pointSummary = summary || {}
        this.dashboard = dashboard || {}
      } catch (error) {
        this.errorMessage = error.message || '请求失败'
        this.targets = []
        this.plans = []
        this.results = []
        this.pointSummary = {}
        this.dashboard = {}
      }
    },
    numberValue(value) {
      const number = Number(value)
      return Number.isFinite(number) ? number : 0
    },
    rateNumber(value) {
      return this.numberValue(value)
    },
    percentText(value) {
      return `${this.rateNumber(value).toFixed(1)}%`
    },
    progressWidth(value) {
      return `${Math.max(0, Math.min(100, this.rateNumber(value)))}%`
    },
    formatNumber(value) {
      return this.numberValue(value).toLocaleString('zh-CN', { maximumFractionDigits: 1 })
    },
    goToTargets() {
      uni.navigateTo({ url: '/pages/sales-director/targets/index' })
    },
    goToPlans() {
      uni.switchTab({ url: '/pages/sales-director/plans/index' })
    },
    goToResults() {
      uni.navigateTo({ url: '/pages/sales-director/results/index' })
    },
    goToReport() {
      uni.switchTab({ url: '/pages/sales-director/report/index' })
    },
    goToWeekly() {
      uni.navigateTo({ url: '/pages/sales-director/weekly/index' })
    },
    goToEvaluation() {
      uni.navigateTo({ url: '/pages/sales-director/evaluation/index' })
    },
    goToScore() {
      uni.navigateTo({ url: '/pages/sales-director/score/index' })
    }
  }
}
</script>

<style scoped>
.home-page {
  width: 100%;
  max-width: 480px;
  margin: 0 auto;
  padding-bottom: 48rpx;
  background: #f5f7fb;
  box-shadow: 0 0 40px rgba(31, 41, 55, 0.08);
}

.home-header {
  min-height: 330rpx;
  padding: 64rpx 34rpx 92rpx;
  color: #ffffff;
  background: linear-gradient(135deg, #1677ff 0%, #4b3cff 52%, #7b2cff 100%);
  border-bottom-left-radius: 34rpx;
  border-bottom-right-radius: 34rpx;
}

.header-bar,
.user-row,
.user-name-row,
.section-heading,
.section-title-row,
.goal-overview,
.goal-detail-row,
.ai-title-row,
.ai-content,
.ai-actions {
  display: flex;
  align-items: center;
}

.header-bar,
.section-heading {
  justify-content: space-between;
}

.header-title,
.header-subtitle,
.user-meta,
.score-label,
.score-summary text,
.goal-label,
.goal-detail-value,
.goal-project__name,
.goal-project__rate,
.goal-project__meta,
.todo-title,
.todo-desc,
.week-value,
.week-label,
.quick-label {
  display: block;
}

.header-title {
  font-size: 39rpx;
  font-weight: 800;
}

.header-subtitle {
  margin-top: 7rpx;
  font-size: 22rpx;
  opacity: 0.82;
}

.header-actions {
  display: flex;
  gap: 16rpx;
}

.header-action {
  width: 54rpx;
  height: 54rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1rpx solid rgba(255, 255, 255, 0.35);
  border-radius: 16rpx;
  font-size: 31rpx;
}

.user-row {
  margin-top: 34rpx;
}

.avatar {
  width: 76rpx;
  height: 76rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex: 0 0 auto;
  border: 4rpx solid rgba(255, 255, 255, 0.75);
  border-radius: 50%;
  color: #4b3cff;
  background: #ffffff;
  font-size: 30rpx;
  font-weight: 800;
}

.user-info {
  min-width: 0;
  margin-left: 20rpx;
}

.user-name-row {
  gap: 14rpx;
}

.user-name {
  font-size: 30rpx;
  font-weight: 700;
}

.role-tag {
  padding: 5rpx 13rpx;
  border-radius: 9rpx;
  background: rgba(255, 255, 255, 0.2);
  font-size: 19rpx;
}

.user-meta {
  margin-top: 7rpx;
  overflow: hidden;
  font-size: 22rpx;
  opacity: 0.86;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.home-content {
  margin-top: -60rpx;
  padding: 0 24rpx;
}

.card {
  border-color: #edf0f7;
  box-shadow: 0 8rpx 28rpx rgba(31, 41, 55, 0.06);
}

.score-card {
  min-height: 134rpx;
  display: flex;
  align-items: center;
  margin-bottom: 24rpx;
  padding: 22rpx 26rpx;
}

.score-label {
  color: #475467;
  font-size: 22rpx;
}

.score-line {
  margin-top: 4rpx;
  color: #5b35ff;
}

.score-value {
  font-size: 48rpx;
  font-weight: 800;
}

.score-unit {
  margin-left: 4rpx;
  font-size: 21rpx;
}

.score-divider {
  width: 1rpx;
  height: 72rpx;
  margin: 0 27rpx;
  background: #e8ecf3;
}

.score-summary {
  flex: 1;
  color: #475467;
  font-size: 21rpx;
  line-height: 1.7;
}

.calendar-badge {
  width: 64rpx;
  height: 64rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  color: #5b35ff;
  background: #f1efff;
  font-size: 23rpx;
  font-weight: 700;
}

.state-card {
  min-height: 150rpx;
}

.retry-button {
  margin-top: 20rpx;
}

.section-heading {
  margin: 30rpx 4rpx 16rpx;
}

.section-heading__title {
  color: #111827;
  font-size: 30rpx;
  font-weight: 800;
}

.section-heading__link {
  color: #4b3cff;
  font-size: 21rpx;
}

.section-title-row {
  gap: 10rpx;
}

.todo-count {
  padding: 2rpx 10rpx;
  border-radius: 999rpx;
  color: #ffffff;
  background: #ff4d4f;
  font-size: 18rpx;
}

.goal-card {
  padding: 26rpx 22rpx 22rpx;
}

.goal-overview {
  gap: 30rpx;
}

.progress-ring {
  width: 174rpx;
  height: 174rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex: 0 0 auto;
  border-radius: 50%;
}

.progress-ring__inner {
  width: 134rpx;
  height: 134rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: #ffffff;
}

.progress-ring__value {
  color: #111827;
  font-size: 38rpx;
  font-weight: 800;
}

.progress-ring__label {
  margin-top: 3rpx;
  color: #667085;
  font-size: 18rpx;
}

.goal-numbers {
  min-width: 0;
  flex: 1;
}

.goal-label {
  color: #667085;
  font-size: 20rpx;
}

.goal-total {
  display: block;
  margin-top: 5rpx;
  overflow: hidden;
  color: #4b3cff;
  font-size: 38rpx;
  font-weight: 800;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.goal-unit {
  font-size: 19rpx;
  font-weight: 500;
}

.goal-detail-row {
  gap: 36rpx;
  margin-top: 16rpx;
}

.goal-detail-value {
  margin-top: 4rpx;
  color: #111827;
  font-size: 25rpx;
  font-weight: 700;
}

.goal-projects {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14rpx;
  margin-top: 24rpx;
}

.goal-project {
  min-width: 0;
  padding: 20rpx;
  border: 1rpx solid #edf0f7;
  border-radius: 14rpx;
  background: #fbfcff;
}

.goal-project__name {
  overflow: hidden;
  color: #344054;
  font-size: 21rpx;
  font-weight: 600;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.goal-project__rate {
  margin-top: 8rpx;
  color: #111827;
  font-size: 30rpx;
  font-weight: 800;
}

.mini-progress {
  height: 8rpx;
  margin-top: 10rpx;
  overflow: hidden;
  border-radius: 999rpx;
  background: #e8ecff;
}

.mini-progress__bar {
  height: 100%;
  border-radius: inherit;
  background: linear-gradient(90deg, #1677ff, #7b2cff);
}

.goal-project__meta {
  margin-top: 9rpx;
  overflow: hidden;
  color: #98a2b3;
  font-size: 18rpx;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.empty-tip {
  margin-top: 22rpx;
  padding: 20rpx;
  border-radius: 12rpx;
  color: #98a2b3;
  background: #f8f9fc;
  text-align: center;
  font-size: 22rpx;
}

.todo-card {
  padding: 0 22rpx;
}

.todo-item {
  min-height: 110rpx;
  display: flex;
  align-items: center;
  border-bottom: 1rpx solid #eef1f6;
}

.todo-item:last-child {
  border-bottom: 0;
}

.todo-icon {
  width: 52rpx;
  height: 52rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex: 0 0 auto;
  border-radius: 13rpx;
  color: #ffffff;
  font-size: 21rpx;
  font-weight: 700;
}

.todo-icon--blue { background: #1677ff; }
.todo-icon--orange { background: #faad14; }
.todo-icon--purple { background: #7b2cff; }

.todo-content {
  min-width: 0;
  flex: 1;
  margin-left: 18rpx;
}

.todo-title {
  color: #1f2937;
  font-size: 24rpx;
  font-weight: 700;
}

.todo-desc {
  margin-top: 6rpx;
  overflow: hidden;
  color: #667085;
  font-size: 19rpx;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.todo-status {
  margin-left: 12rpx;
  color: #ff4d4f;
  font-size: 20rpx;
}

.todo-status--muted {
  color: #667085;
}

.home-ai-card {
  margin-top: 30rpx;
  padding: 24rpx;
  background: linear-gradient(135deg, #633bff 0%, #7b2cff 55%, #d946ef 100%);
  box-shadow: 0 10rpx 28rpx rgba(91, 53, 255, 0.2);
}

.ai-title-row {
  gap: 12rpx;
}

.ai-card__title {
  margin: 0;
  font-size: 29rpx;
}

.ai-tag {
  padding: 4rpx 12rpx;
  border-radius: 999rpx;
  color: #ffffff;
  background: rgba(255, 255, 255, 0.2);
  font-size: 18rpx;
}

.ai-content {
  gap: 18rpx;
  margin-top: 18rpx;
}

.ai-avatar {
  width: 76rpx;
  height: 76rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex: 0 0 auto;
  border: 5rpx solid rgba(255, 255, 255, 0.4);
  border-radius: 24rpx;
  color: #4b3cff;
  background: #ffffff;
  font-size: 24rpx;
  font-weight: 900;
}

.ai-message {
  min-height: 76rpx;
  display: flex;
  align-items: center;
  flex: 1;
  padding: 15rpx 18rpx;
  border-radius: 14rpx;
  background: rgba(255, 255, 255, 0.14);
}

.ai-card__body {
  font-size: 21rpx;
  line-height: 1.55;
}

.ai-actions {
  gap: 12rpx;
  margin-top: 20rpx;
}

.ai-button {
  height: 58rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex: 1;
  border-radius: 12rpx;
  color: #5b35ff;
  background: #ffffff;
  font-size: 20rpx;
  font-weight: 700;
}

.ai-button::after,
.quick-entry::after {
  border: 0;
}

.week-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 10rpx;
}

.week-item {
  min-width: 0;
  padding: 20rpx 8rpx;
  border: 1rpx solid #edf0f7;
  border-radius: 14rpx;
  background: #ffffff;
  text-align: center;
}

.week-value {
  overflow: hidden;
  color: #1f2937;
  font-size: 25rpx;
  font-weight: 800;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.week-label {
  margin-top: 7rpx;
  color: #667085;
  font-size: 17rpx;
}

.quick-grid {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 10rpx;
}

.quick-entry {
  min-width: 0;
  height: auto;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: flex-start;
  padding: 18rpx 4rpx 14rpx;
  border: 1rpx solid #edf0f7;
  border-radius: 14rpx;
  color: #344054;
  background: #ffffff;
  line-height: 1.2;
  box-shadow: 0 4rpx 16rpx rgba(31, 41, 55, 0.04);
}

.quick-icon {
  width: 52rpx;
  height: 52rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 15rpx;
  font-size: 21rpx;
  font-weight: 800;
}

.quick-icon--blue { color: #1677ff; background: #eaf3ff; }
.quick-icon--violet { color: #7b2cff; background: #f1eaff; }
.quick-icon--green { color: #00b578; background: #e8fff6; }
.quick-icon--orange { color: #fa8c16; background: #fff4e6; }
.quick-icon--purple { color: #4b3cff; background: #eeecff; }

.quick-label {
  margin-top: 10rpx;
  overflow: hidden;
  font-size: 17rpx;
  font-weight: 600;
  text-overflow: ellipsis;
  white-space: nowrap;
}

@media (max-width: 360px) {
  .goal-overview {
    gap: 18rpx;
  }

  .progress-ring {
    width: 150rpx;
    height: 150rpx;
  }

  .progress-ring__inner {
    width: 114rpx;
    height: 114rpx;
  }

  .quick-label {
    font-size: 15rpx;
  }
}
</style>
