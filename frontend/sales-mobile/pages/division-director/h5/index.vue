<template>
  <view class="page division-page">
    <view class="director-hero">
      <view class="director-hero__top">
        <button class="icon-button" @click="loadData">☰</button>
        <text class="director-hero__title">事业部经营总览</text>
        <button class="icon-button" @click="loadData">↻</button>
      </view>
      <view class="director-hero__body">
        <text class="director-hero__greeting">上午好，{{ displayName }}</text>
        <text class="director-hero__meta">{{ divisionText }} · {{ profile.positionName || profile.roleName || '事业部总监' }}</text>
      </view>
    </view>

    <view class="division-content">
      <view v-if="entryDenied" class="card state-card">
        <text class="list-title">暂无事业部总监入口权限</text>
        <text class="list-desc">当前角色 {{ profile.roleName || profile.roleCode || '-' }}，数据范围 {{ profile.dataScope || '-' }}</text>
        <button class="ghost-button retry-button" @click="loadData">刷新权限</button>
      </view>

      <view v-if="errorMessage" class="card state-card">
        <text class="list-title">数据加载失败</text>
        <text class="list-desc">{{ errorMessage }}</text>
        <button class="ghost-button retry-button" @click="loadData">重试</button>
      </view>

      <view v-if="!entryDenied" class="metric-grid">
        <view class="card metric-card">
          <text class="metric-label">事业部目标</text>
          <text class="metric-value">{{ dashboard.targetCount || targets.length }}</text>
          <text class="metric-meta">目标记录</text>
        </view>
        <view class="card metric-card">
          <text class="metric-label">平均达成率</text>
          <text class="metric-value">{{ percentText(dashboard.avgTargetRate) }}</text>
          <text class="metric-meta">按事业部权限</text>
        </view>
        <view class="card metric-card">
          <text class="metric-label">过程记录</text>
          <text class="metric-value">{{ dashboard.processCount || processCount }}</text>
          <text class="metric-meta">计划 + 结果</text>
        </view>
        <view class="card metric-card">
          <text class="metric-label">待确认</text>
          <text class="metric-value">{{ pendingCount }}</text>
          <text class="metric-meta">计划/结果</text>
        </view>
      </view>

      <view v-if="!entryDenied" class="mini-stat-row">
        <view><text>{{ officeRankings.length }}</text><text>办事处</text></view>
        <view><text>{{ dailyReports.length }}</text><text>日报</text></view>
        <view><text>{{ weeklyReports.length }}</text><text>周报</text></view>
        <view><text>{{ keyProjectCount }}</text><text>重点项目</text></view>
      </view>

      <view v-if="!entryDenied" class="card profile-card">
        <view class="profile-row">
          <text>姓名</text>
          <text>{{ profile.username || '-' }}</text>
        </view>
        <view class="profile-row">
          <text>工号</text>
          <text>{{ profile.employeeNo || '-' }}</text>
        </view>
        <view class="profile-row">
          <text>职务</text>
          <text>{{ profile.positionName || profile.roleName || '-' }}</text>
        </view>
        <view class="profile-row">
          <text>事业部</text>
          <text>{{ profile.divisionName || divisionText }}</text>
        </view>
        <view class="profile-row">
          <text>上级</text>
          <text>{{ profile.managerName || '-' }}</text>
        </view>
      </view>

      <view v-if="!entryDenied" class="section-title">
        <text>目标达成进度</text>
        <text class="section-link" @click="goModule('targets')">更多</text>
      </view>
      <view v-if="!entryDenied" class="card progress-card">
        <view v-for="item in targetProgress" :key="item.name" class="progress-row">
          <view class="progress-row__head">
            <text>{{ item.name }}</text>
            <text>{{ percentText(item.rate) }}</text>
          </view>
          <view class="progress-track">
            <view class="progress-fill" :style="{ width: boundedPercent(item.rate) + '%' }"></view>
          </view>
        </view>
      </view>

      <view v-if="!entryDenied" class="section-title">
        <text>办事处目标明细</text>
        <text class="section-link" @click="goModule('offices')">查看</text>
      </view>
      <view v-if="!entryDenied" class="card list-card">
        <view v-if="officeRankings.length === 0" class="empty-line">暂无办事处目标明细</view>
        <view v-for="item in officeRankings.slice(0, 4)" :key="item.officeId" class="office-row" @click="goModule('offices')">
          <view>
            <text class="list-title">{{ item.officeName || `办事处 ${item.officeId}` }}</text>
            <text class="list-desc">负责人 {{ item.managerName || '未配置' }} · 销售主任 {{ item.salesDirectorCount || 0 }} 人</text>
          </view>
          <text class="pill">{{ item.salesDirectorCount || 0 }}人</text>
        </view>
      </view>

      <view v-if="!entryDenied" class="section-title">
        <text>日报与周报</text>
        <text class="section-link" @click="goModule('offices')">查看</text>
      </view>
      <view v-if="!entryDenied" class="card list-card">
        <view v-if="dailyReports.length === 0 && weeklyReports.length === 0" class="empty-line">暂无可见日报或周报</view>
        <view v-for="item in dailyReports.slice(0, 2)" :key="'daily-' + item.id" class="report-row" @click="goModule('offices')">
          <text class="report-tag">日报</text>
          <view>
            <text class="list-title">{{ item.username || '-' }} · {{ item.reportDate || '-' }}</text>
            <text class="list-desc">{{ item.officeName || '-' }} · {{ item.workSummary || item.todaySummary || '-' }}</text>
          </view>
        </view>
        <view v-for="item in weeklyReports.slice(0, 2)" :key="'weekly-' + item.id" class="report-row" @click="goModule('offices')">
          <text class="report-tag">周报</text>
          <view>
            <text class="list-title">{{ item.username || '-' }} · {{ item.periodCode || '-' }}</text>
            <text class="list-desc">{{ item.officeName || '-' }} · {{ item.workSummary || item.weekSummary || '-' }}</text>
          </view>
        </view>
      </view>
    </view>

    <division-director-tab-bar active="home" />
  </view>
</template>

<script>
import { fetchMonthlyTargets } from '../../../api/target'
import {
  fetchDivisionCurrentProfile,
  fetchDivisionDataScope,
  fetchDivisionDailyReports,
  fetchDivisionOffices,
  fetchDivisionWeeklyReports
} from '../../../api/divisionDirector'

export default {
  name: 'DivisionDirectorH5Page',
  data() {
    return {
      errorMessage: '',
      targets: [],
      dailyReports: [],
      weeklyReports: [],
      officeRankings: [],
      dashboard: {},
      profile: {},
      dataScope: {}
    }
  },
  computed: {
    displayName() {
      return this.profile.username || '事业部总监'
    },
    divisionText() {
      if (this.profile.divisionName) {
        return this.profile.divisionName
      }
      const divisionId = this.dataScope.divisionId || this.profile.divisionId
      return divisionId ? `事业部 ${divisionId}` : '事业部数据权限'
    },
    processCount() {
      return this.dailyReports.length + this.weeklyReports.length
    },
    pendingCount() {
      return Number(this.dashboard.pendingPlanCount || 0) + Number(this.dashboard.pendingResultCount || 0)
    },
    keyProjectCount() {
      return 0
    },
    entryDenied() {
      return this.profile && this.profile.entryAllowed === false
    },
    targetProgress() {
      const rows = this.targets.slice(0, 4).map((item) => ({
        name: item.indicatorName || item.categoryName || '目标',
        rate: item.achievementRate
      }))
      if (rows.length > 0) {
        return rows
      }
      return [{ name: '事业部整体达成', rate: this.dashboard.avgTargetRate || 0 }]
    }
  },
  onLoad() {
    this.loadData()
  },
  methods: {
    async loadData() {
      this.errorMessage = ''
      try {
        const [profile, dataScope] = await Promise.all([
          fetchDivisionCurrentProfile(),
          fetchDivisionDataScope()
        ])
        this.profile = profile || {}
        this.dataScope = dataScope || {}
        if (this.entryDenied) {
          this.resetBusinessData()
          return
        }
        const [officeRankings, targetPage, dailyReports, weeklyReports] = await Promise.all([
          fetchDivisionOffices().catch(() => []),
          fetchMonthlyTargets({ pageNo: 1, pageSize: 50 }).catch(() => []),
          fetchDivisionDailyReports().catch(() => []),
          fetchDivisionWeeklyReports().catch(() => [])
        ])
        this.officeRankings = Array.isArray(officeRankings) ? officeRankings : []
        this.targets = Array.isArray(targetPage) ? targetPage : (targetPage.records || [])
        this.dailyReports = Array.isArray(dailyReports) ? dailyReports : []
        this.weeklyReports = Array.isArray(weeklyReports) ? weeklyReports : []
        this.dashboard = {
          targetCount: this.targets.length,
          processCount: this.processCount,
          pendingPlanCount: 0,
          pendingResultCount: 0,
          avgTargetRate: this.averageTargetRate(this.targets)
        }
      } catch (error) {
        this.errorMessage = error.message || '请求失败'
        this.resetBusinessData()
      }
    },
    resetBusinessData() {
      this.dashboard = {}
      this.officeRankings = []
      this.targets = []
      this.dailyReports = []
      this.weeklyReports = []
    },
    percentText(value) {
      const numeric = Number(value)
      return `${(Number.isFinite(numeric) ? numeric : 0).toFixed(1)}%`
    },
    boundedPercent(value) {
      const numeric = Number(value)
      if (!Number.isFinite(numeric)) {
        return 0
      }
      return Math.max(0, Math.min(100, numeric))
    },
    averageTargetRate(rows) {
      if (!Array.isArray(rows) || rows.length === 0) {
        return 0
      }
      const values = rows.map((item) => Number(item.achievementRate)).filter((item) => Number.isFinite(item))
      if (values.length === 0) {
        return 0
      }
      return values.reduce((sum, item) => sum + item, 0) / values.length
    },
    goModule(moduleKey) {
      uni.navigateTo({ url: `/pages/division-director/module/index?module=${moduleKey}` })
    }
  }
}
</script>

<style scoped>
.division-page {
  background: #f6f7fb;
}

.director-hero {
  min-height: 330rpx;
  padding: calc(34rpx + env(safe-area-inset-top)) 28rpx 76rpx;
  color: #ffffff;
  background: linear-gradient(145deg, #1677ff 0%, #4b3cff 48%, #7b2cff 100%);
  border-bottom-left-radius: 30rpx;
  border-bottom-right-radius: 30rpx;
}

.director-hero__top {
  display: grid;
  grid-template-columns: 58rpx 1fr 58rpx;
  align-items: center;
}

.director-hero__title {
  font-size: 32rpx;
  font-weight: 800;
  text-align: center;
}

.icon-button {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 58rpx;
  height: 58rpx;
  color: #ffffff;
  font-size: 32rpx;
}

.director-hero__body {
  margin-top: 48rpx;
}

.director-hero__greeting,
.director-hero__meta {
  display: block;
}

.director-hero__greeting {
  font-size: 36rpx;
  font-weight: 800;
}

.director-hero__meta {
  margin-top: 14rpx;
  font-size: 24rpx;
  opacity: 0.88;
}

.division-content {
  padding: 0 24rpx 150rpx;
  margin-top: -54rpx;
}

.metric-card {
  min-height: 168rpx;
  margin-bottom: 0;
}

.metric-meta {
  display: block;
  margin-top: 8rpx;
  color: #8a94a6;
  font-size: 21rpx;
}

.mini-stat-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  margin-top: 20rpx;
  border: 1rpx solid #edf0f7;
  border-radius: 16rpx;
  background: #ffffff;
}

.mini-stat-row view {
  padding: 22rpx 6rpx;
  text-align: center;
  border-right: 1rpx solid #edf0f7;
}

.mini-stat-row view:last-child {
  border-right: 0;
}

.mini-stat-row text {
  display: block;
}

.mini-stat-row text:first-child {
  color: #111827;
  font-size: 30rpx;
  font-weight: 800;
}

.mini-stat-row text:last-child {
  margin-top: 6rpx;
  color: #667085;
  font-size: 20rpx;
}

.profile-card {
  margin-top: 20rpx;
}

.profile-row {
  display: flex;
  justify-content: space-between;
  gap: 18rpx;
  padding: 14rpx 0;
  color: #667085;
  font-size: 23rpx;
  border-bottom: 1rpx solid #edf0f7;
}

.profile-row:last-child {
  border-bottom: 0;
}

.profile-row text:last-child {
  max-width: 470rpx;
  color: #111827;
  text-align: right;
}

.progress-card,
.list-card {
  padding-top: 10rpx;
  padding-bottom: 10rpx;
}

.progress-row {
  padding: 20rpx 0;
  border-bottom: 1rpx solid #eef1f6;
}

.progress-row:last-child {
  border-bottom: 0;
}

.progress-row__head,
.office-row,
.report-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18rpx;
}

.progress-row__head {
  color: #344054;
  font-size: 24rpx;
}

.progress-row__head text:last-child {
  color: #00a870;
  font-weight: 800;
}

.progress-track {
  height: 12rpx;
  margin-top: 16rpx;
  border-radius: 999rpx;
  background: #e8ecf3;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  border-radius: inherit;
  background: linear-gradient(90deg, #1677ff, #7b2cff);
}

.office-row,
.report-row {
  padding: 22rpx 0;
  border-bottom: 1rpx solid #eef1f6;
}

.office-row:last-child,
.report-row:last-child {
  border-bottom: 0;
}

.report-row {
  justify-content: flex-start;
}

.report-tag {
  flex: 0 0 auto;
  padding: 8rpx 12rpx;
  border-radius: 10rpx;
  color: #4b3cff;
  background: #f1efff;
  font-size: 21rpx;
  font-weight: 800;
}

.empty-line {
  padding: 40rpx 0;
  color: #98a2b3;
  font-size: 24rpx;
  text-align: center;
}

.state-card {
  min-height: 150rpx;
}

.retry-button {
  margin-top: 20rpx;
}
</style>
