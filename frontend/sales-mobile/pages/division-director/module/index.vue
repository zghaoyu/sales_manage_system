<template>
  <view class="page module-page">
    <mobile-back-button />
    <view class="module-header">
      <text class="module-header__title">{{ moduleMeta.name }}</text>
      <text class="module-header__meta">{{ moduleMeta.desc }}</text>
    </view>

    <view class="module-content">
      <view v-if="errorMessage" class="card state-card">
        <text class="list-title">模块加载失败</text>
        <text class="list-desc">{{ errorMessage }}</text>
        <button class="ghost-button retry-button" @click="loadData">重试</button>
      </view>

      <view class="filter-bar">
        <button
          v-for="item in moduleTabs"
          :key="item.key"
          :class="['filter-chip', moduleKey === item.key ? 'is-active' : '']"
          @click="switchModule(item.key)"
        >
          {{ item.label }}
        </button>
      </view>

      <view v-if="moduleKey === 'offices'" class="card list-card">
        <view class="summary-grid">
          <view><text>{{ officeRankings.length }}</text><text>办事处</text></view>
          <view><text>{{ managers.length }}</text><text>经理</text></view>
          <view><text>{{ salesDirectors.length }}</text><text>销售主任</text></view>
        </view>
        <view v-if="officeRankings.length === 0" class="empty-line">暂无办事处数据</view>
        <view v-for="item in officeRankings" :key="item.officeId" class="business-row">
          <view class="row-head">
            <text class="list-title">{{ item.officeName || `办事处 ${item.officeId}` }}</text>
            <text class="pill">{{ item.salesDirectorCount || 0 }}人</text>
          </view>
          <text class="list-desc">负责人：{{ item.managerName || '未配置' }}</text>
          <view class="sub-list">
            <text class="sub-title">办事处经理</text>
            <text v-if="officeManagers(item.officeId).length === 0" class="list-desc">暂无办事处经理</text>
            <view v-for="user in officeManagers(item.officeId)" :key="'manager-' + user.userId" class="person-row">
              <text>{{ user.username }} · {{ user.employeeNo }}</text>
              <text>{{ user.positionName || user.roleName || '-' }}</text>
            </view>
            <text class="sub-title">销售主任</text>
            <text v-if="officeSalesDirectors(item.officeId).length === 0" class="list-desc">暂无销售主任</text>
            <view v-for="user in officeSalesDirectors(item.officeId)" :key="'director-' + user.userId" class="person-row">
              <text>{{ user.username }} · {{ user.employeeNo }}</text>
              <text>上级：{{ user.managerName || '-' }}</text>
            </view>
          </view>
        </view>
      </view>

      <view v-if="moduleKey === 'offices'" class="card list-card">
        <view class="section-mini-title">下级日报</view>
        <view v-if="dailyReports.length === 0" class="empty-line">暂无日报</view>
        <view v-for="item in dailyReports.slice(0, 20)" :key="item.id" class="business-row">
          <view class="row-head">
            <text class="list-title">{{ item.username || '-' }} · {{ item.reportDate || '-' }}</text>
            <text class="pill">{{ item.roleName || '下级人员' }}</text>
          </view>
          <text class="list-desc">{{ item.officeName || '-' }} · {{ item.workSummary || item.todaySummary || '-' }}</text>
          <text class="list-desc">问题：{{ item.problemDesc || '-' }} · 支持：{{ item.supportContent || '-' }}</text>
        </view>
      </view>

      <view v-if="moduleKey === 'offices'" class="card list-card">
        <view class="section-mini-title">下级周报</view>
        <view v-if="weeklyReports.length === 0" class="empty-line">暂无周报</view>
        <view v-for="item in weeklyReports.slice(0, 20)" :key="item.id" class="business-row">
          <view class="row-head">
            <text class="list-title">{{ item.username || '-' }} · {{ item.periodCode || '-' }}</text>
            <text class="pill">{{ item.roleName || '下级人员' }}</text>
          </view>
          <text class="list-desc">{{ item.officeName || '-' }} · {{ item.workSummary || item.weekSummary || '-' }}</text>
          <text class="list-desc">下周计划：{{ item.nextWeekPlan || '-' }}</text>
        </view>
      </view>

      <view v-if="moduleKey === 'targets'" class="card list-card">
        <view class="summary-grid">
          <view><text>{{ targets.length }}</text><text>目标数</text></view>
          <view><text>{{ percentText(dashboard.avgTargetRate) }}</text><text>平均达成</text></view>
          <view><text>{{ pendingCount }}</text><text>待确认</text></view>
        </view>
        <view v-if="targets.length === 0" class="empty-line">暂无目标数据</view>
        <view v-for="item in targets" :key="item.id" class="business-row">
          <view class="row-head">
            <text class="list-title">{{ item.indicatorName || '销量目标' }}</text>
            <text class="success-pill pill">{{ percentText(item.achievementRate) }}</text>
          </view>
          <text class="list-desc">{{ item.periodCode || '-' }} · {{ item.officeName || item.officeId || '事业部' }}</text>
          <text class="list-desc">目标 {{ formatNumber(item.targetValue) }}{{ item.unit || '' }} · 实际 {{ formatNumber(item.actualValue) }}{{ item.unit || '' }}</text>
        </view>
      </view>

      <view v-if="moduleKey === 'profile'" class="card list-card">
        <view class="profile-line">
          <text>姓名</text>
          <text>{{ profile.username || '-' }}</text>
        </view>
        <view class="profile-line">
          <text>工号</text>
          <text>{{ profile.employeeNo || '-' }}</text>
        </view>
        <view class="profile-line">
          <text>职务</text>
          <text>{{ profile.positionName || profile.roleName || '-' }}</text>
        </view>
        <view class="profile-line">
          <text>事业部</text>
          <text>{{ profile.divisionName || profile.divisionId || '-' }}</text>
        </view>
        <view class="profile-line">
          <text>直属上级</text>
          <text>{{ profile.managerName || '-' }}</text>
        </view>
        <view class="profile-line">
          <text>数据范围</text>
          <text>{{ dataScope.dataScope || profile.dataScope || '-' }}</text>
        </view>
        <view class="profile-line">
          <text>可见办事处</text>
          <text>{{ officeRankings.length }} 个</text>
        </view>
        <view class="profile-line">
          <text>可见人员</text>
          <text>{{ managers.length + salesDirectors.length }} 人</text>
        </view>
      </view>
    </view>

    <division-director-tab-bar :active="activeTab" />
  </view>
</template>

<script>
import { fetchMonthlyTargets } from '../../../api/target'
import {
  fetchDivisionCurrentProfile,
  fetchDivisionDailyReports,
  fetchDivisionDataScope,
  fetchDivisionManagers,
  fetchDivisionOffices,
  fetchDivisionSalesDirectors,
  fetchDivisionWeeklyReports
} from '../../../api/divisionDirector'

const MODULES = {
  offices: { name: '办事处与人员', desc: '查看本事业部办事处、经理、销售主任、日报和周报', tab: 'offices' },
  targets: { name: '销量目标达成', desc: '查看事业部、办事处、销售主任目标达成', tab: 'targets' },
  profile: { name: '我的信息', desc: '查看总监身份、事业部和数据权限', tab: 'profile' }
}

export default {
  name: 'DivisionDirectorModulePage',
  data() {
    return {
      moduleKey: 'offices',
      errorMessage: '',
      dashboard: {},
      targets: [],
      dailyReports: [],
      weeklyReports: [],
      officeRankings: [],
      managers: [],
      salesDirectors: [],
      profile: {},
      dataScope: {},
      moduleTabs: [
        { key: 'offices', label: '办事处' },
        { key: 'targets', label: '目标' },
        { key: 'profile', label: '我的' }
      ]
    }
  },
  computed: {
    moduleMeta() {
      return MODULES[this.moduleKey] || MODULES.offices
    },
    activeTab() {
      return this.moduleMeta.tab
    },
    pendingCount() {
      return Number(this.dashboard.pendingPlanCount || 0) + Number(this.dashboard.pendingResultCount || 0)
    },
  },
  onLoad(options = {}) {
    this.moduleKey = MODULES[options.module] ? options.module : 'offices'
    this.loadData()
  },
  methods: {
    async loadData() {
      this.errorMessage = ''
      try {
        const [profile, dataScope, officeRankings, managers, salesDirectors, targetPage, dailyReports, weeklyReports] = await Promise.all([
          fetchDivisionCurrentProfile().catch(() => ({})),
          fetchDivisionDataScope().catch(() => ({})),
          fetchDivisionOffices().catch(() => []),
          fetchDivisionManagers().catch(() => []),
          fetchDivisionSalesDirectors().catch(() => []),
          fetchMonthlyTargets({ pageNo: 1, pageSize: 100 }).catch(() => []),
          fetchDivisionDailyReports().catch(() => []),
          fetchDivisionWeeklyReports().catch(() => [])
        ])
        this.profile = profile || {}
        this.dataScope = dataScope || {}
        this.officeRankings = Array.isArray(officeRankings) ? officeRankings : []
        this.managers = Array.isArray(managers) ? managers : []
        this.salesDirectors = Array.isArray(salesDirectors) ? salesDirectors : []
        this.targets = Array.isArray(targetPage) ? targetPage : (targetPage.records || [])
        this.dailyReports = Array.isArray(dailyReports) ? dailyReports : []
        this.weeklyReports = Array.isArray(weeklyReports) ? weeklyReports : []
        this.dashboard = {
          avgTargetRate: this.averageTargetRate(this.targets),
          pendingPlanCount: 0,
          pendingResultCount: 0
        }
      } catch (error) {
        this.errorMessage = error.message || '请求失败'
      }
    },
    switchModule(key) {
      this.moduleKey = key
    },
    percentText(value) {
      const number = Number(value)
      return `${(Number.isFinite(number) ? number : 0).toFixed(1)}%`
    },
    formatNumber(value) {
      const number = Number(value)
      return (Number.isFinite(number) ? number : 0).toLocaleString('zh-CN', { maximumFractionDigits: 1 })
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
    officeManagers(officeId) {
      return this.managers.filter((item) => String(item.officeId) === String(officeId))
    },
    officeSalesDirectors(officeId) {
      return this.salesDirectors.filter((item) => String(item.officeId) === String(officeId))
    }
  }
}
</script>

<style scoped>
.module-page {
  background: #f6f7fb;
}

.module-header {
  min-height: 220rpx;
  padding: calc(58rpx + env(safe-area-inset-top)) 32rpx 58rpx;
  color: #ffffff;
  text-align: center;
  background: linear-gradient(145deg, #1677ff 0%, #4b3cff 48%, #7b2cff 100%);
  border-bottom-left-radius: 30rpx;
  border-bottom-right-radius: 30rpx;
}

.module-header__title,
.module-header__meta {
  display: block;
}

.module-header__title {
  font-size: 34rpx;
  font-weight: 800;
}

.module-header__meta {
  margin-top: 14rpx;
  font-size: 24rpx;
  opacity: 0.88;
}

.module-content {
  padding: 0 24rpx 150rpx;
  margin-top: -34rpx;
}

.filter-bar {
  display: flex;
  gap: 12rpx;
  overflow-x: auto;
  margin-bottom: 20rpx;
  padding: 4rpx 2rpx 8rpx;
}

.filter-chip {
  flex: 0 0 auto;
  height: 58rpx;
  padding: 0 22rpx;
  border: 1rpx solid #dfe5f2;
  border-radius: 999rpx;
  color: #667085;
  background: #ffffff;
  font-size: 24rpx;
}

.filter-chip.is-active {
  color: #ffffff;
  border-color: transparent;
  background: linear-gradient(135deg, #1677ff, #7b2cff);
  font-weight: 800;
}

.list-card {
  padding-top: 8rpx;
  padding-bottom: 8rpx;
}

.summary-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  margin-bottom: 10rpx;
  border-bottom: 1rpx solid #eef1f6;
}

.summary-grid view {
  padding: 18rpx 6rpx;
  text-align: center;
}

.summary-grid text {
  display: block;
}

.summary-grid text:first-child {
  color: #4b3cff;
  font-size: 30rpx;
  font-weight: 800;
}

.summary-grid text:last-child {
  margin-top: 6rpx;
  color: #667085;
  font-size: 20rpx;
}

.business-row {
  padding: 24rpx 0;
  border-bottom: 1rpx solid #eef1f6;
}

.business-row:last-child {
  border-bottom: 0;
}

.row-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16rpx;
}

.row-actions {
  display: flex;
  justify-content: flex-end;
  gap: 14rpx;
  margin-top: 18rpx;
}

.mini-button {
  height: 56rpx;
  padding: 0 22rpx;
  border: 1rpx solid #d9ddff;
  border-radius: 10rpx;
  color: #4b3cff;
  font-size: 22rpx;
}

.sub-list {
  margin-top: 18rpx;
  padding: 16rpx;
  border-radius: 14rpx;
  background: #f8f9fc;
}

.sub-title,
.section-mini-title {
  display: block;
  margin: 10rpx 0;
  color: #111827;
  font-size: 24rpx;
  font-weight: 800;
}

.person-row,
.profile-line {
  display: flex;
  justify-content: space-between;
  gap: 18rpx;
  padding: 12rpx 0;
  color: #475467;
  font-size: 23rpx;
  border-bottom: 1rpx solid #edf0f7;
}

.person-row:last-child,
.profile-line:last-child {
  border-bottom: 0;
}

.person-row text:last-child,
.profile-line text:last-child {
  color: #111827;
  text-align: right;
}

.empty-line {
  padding: 42rpx 0;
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
