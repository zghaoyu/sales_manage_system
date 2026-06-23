<template>
  <view class="page manager-page">
    <view class="manager-hero">
      <view class="hero-top"><text class="hero-menu">☰</text><text class="hero-title">首页工作台</text><text class="hero-bell">●</text></view>
      <view class="identity-card">
        <view class="avatar">{{ initials(userName) }}</view>
        <view class="identity-main">
          <text class="identity-title">{{ greeting }}，{{ userName }}</text>
          <text class="identity-meta">{{ dashboard.officeName || '当前办事处' }} · {{ employeeNo }}</text>
          <text class="identity-update">数据更新：{{ updateTime }}</text>
        </view>
      </view>
    </view>

    <view class="manager-content">
      <view v-if="warnings.length" class="warning-card">
        <text>{{ warnings.join('；') }}</text>
        <text class="section-link" @click="loadDashboard">重试</text>
      </view>

      <view class="section-heading"><text>今日团队概览</text></view>
      <view class="overview-grid">
        <view v-for="metric in metrics" :key="metric.label" :class="['overview-card', metric.tone]">
          <text class="overview-label">{{ metric.label }}</text>
          <text class="overview-value">{{ metric.value }}</text>
          <text class="overview-meta">{{ metric.meta }}</text>
          <view class="overview-progress"><view :style="{ width: metric.progress + '%' }" /></view>
        </view>
      </view>

      <view class="section-heading">
        <text>待办事项</text><text class="count-badge">{{ pendingTotal }}</text>
        <text class="section-link heading-link" @click="goApprovals">进入待审核中心 ›</text>
      </view>
      <view class="card todo-card">
        <view v-for="item in todos" :key="item.key" class="todo-row" @click="goApprovals(item.key)">
          <view :class="['todo-icon', item.tone]">{{ item.icon }}</view>
          <view class="todo-main"><text class="list-title">{{ item.title }}</text><text class="list-desc">{{ item.desc }}</text></view>
          <text class="todo-count">{{ item.count }} ›</text>
        </view>
      </view>

      <view class="section-heading"><text>AI风险预警</text><text class="section-link">查看全部 ›</text></view>
      <view class="risk-card">
        <view class="risk-icon">!</view>
        <view><text class="list-title">团队执行风险监测</text><text class="list-desc">当前有 {{ pendingTotal }} 项流程待处理，请优先关注超期待办。</text></view>
        <text class="risk-level">关注</text>
      </view>

      <view class="section-heading"><text>核心功能</text></view>
      <view class="function-grid">
        <view v-for="item in functions" :key="item.label" class="function-card" @click="item.action">
          <view :class="['function-icon', item.tone]">{{ item.icon }}</view>
          <text>{{ item.label }}</text>
          <text class="function-desc">{{ item.desc }}</text>
        </view>
      </view>
    </view>
    <office-manager-tab-bar current="home" :badge="pendingTotal" />
  </view>
</template>

<script>
import {
  fetchOfficeManagerDashboard,
  fetchPendingPlanChanges,
  fetchPendingPlans,
  fetchPendingResults
} from '../../../api/officeManager'
import { getCurrentUserCache } from '../../../utils/token'

export default {
  name: 'OfficeManagerWorkbenchPage',
  data() {
    return {
      dashboard: {}, pendingPlans: [], pendingChanges: [], pendingResults: [], warnings: [], updateTime: '--:--'
    }
  },
  computed: {
    currentUser() { return getCurrentUserCache() || {} },
    userName() { return this.currentUser.username || this.currentUser.employeeNo || '办事处经理' },
    employeeNo() { return this.currentUser.employeeNo || '-' },
    greeting() { return new Date().getHours() < 12 ? '上午好' : '下午好' },
    pendingTotal() { return this.pendingPlans.length + this.pendingChanges.length + this.pendingResults.length },
    metrics() {
      const rate = Number(this.dashboard.targetRate || 0)
      return [
        { label: '销售目标达成率', value: `${rate.toFixed(1)}%`, meta: '本办事处实时目标', progress: Math.min(rate, 100), tone: 'blue' },
        { label: '团队成员', value: `${this.dashboard.teamMemberCount || 0} 人`, meta: '在岗销售主任', progress: 100, tone: 'indigo' },
        { label: '重点项目完成率', value: '--', meta: '暂无独立统计接口', progress: 0, tone: 'green' },
        { label: '待办流程', value: `${this.pendingTotal} 项`, meta: '计划、变更与结果', progress: Math.min(this.pendingTotal * 10, 100), tone: 'orange' }
      ]
    },
    todos() {
      return [
        { key: 'plan', title: '计划待审核', desc: '销售主任提交的工作计划', count: this.pendingPlans.length, icon: '计', tone: 'blue' },
        { key: 'change', title: '计划变更待审批', desc: '计划调整与协助申请', count: this.pendingChanges.length, icon: '变', tone: 'purple' },
        { key: 'result', title: '工作结果待审核', desc: '销售主任提交的实际结果', count: this.pendingResults.length, icon: '果', tone: 'orange' }
      ]
    },
    functions() {
      return [
        { label: '团队成员', desc: '查看成员详情', icon: '团', tone: 'blue', action: this.goTeam },
        { label: '团队目标', desc: '目标达成分析', icon: '标', tone: 'purple', action: this.goTargets },
        { label: '办事处目标', desc: '办事处总览', icon: '办', tone: 'green', action: this.goTargets },
        { label: '待审核计划', desc: `${this.pendingPlans.length} 项`, icon: '计', tone: 'blue', action: () => this.goApprovals('plan') },
        { label: '待审批变更', desc: `${this.pendingChanges.length} 项`, icon: '变', tone: 'purple', action: () => this.goApprovals('change') },
        { label: '待审核结果', desc: `${this.pendingResults.length} 项`, icon: '果', tone: 'orange', action: () => this.goApprovals('result') },
        { label: '每日评价', desc: '从团队成员进入', icon: '评', tone: 'red', action: this.goTeam },
        { label: '周评分', desc: '从团队成员进入', icon: '分', tone: 'purple', action: this.goTeam },
        { label: '目标完成分析', desc: '趋势与排行', icon: '析', tone: 'green', action: this.goTargets }
      ]
    }
  },
  onLoad() { this.loadDashboard() },
  onPullDownRefresh() { this.loadDashboard().finally(() => uni.stopPullDownRefresh()) },
  methods: {
    async loadDashboard() {
      this.warnings = []
      const requests = [fetchOfficeManagerDashboard(), fetchPendingPlans(), fetchPendingPlanChanges(), fetchPendingResults()]
      const settled = await Promise.all(requests.map((promise) => promise.then((value) => ({ value })).catch((error) => ({ error }))))
      if (!settled[0].error) this.dashboard = settled[0].value || {}
      if (!settled[1].error) this.pendingPlans = Array.isArray(settled[1].value) ? settled[1].value : []
      if (!settled[2].error) this.pendingChanges = Array.isArray(settled[2].value) ? settled[2].value : []
      if (!settled[3].error) this.pendingResults = Array.isArray(settled[3].value) ? settled[3].value : []
      const labels = ['驾驶舱', '待审计划', '待审变更', '待审结果']
      settled.forEach((item, index) => { if (item.error) this.warnings.push(`${labels[index]}加载失败：${item.error.message || '请求失败'}`) })
      this.updateTime = new Date().toTimeString().slice(0, 5)
    },
    initials(name) { return (name || '管').slice(0, 1) },
    goApprovals(tab = 'all') { uni.navigateTo({ url: `/pages/office-manager/approvals/index?tab=${tab}` }) },
    goTargets() { uni.redirectTo({ url: '/pages/office-manager/targets/index' }) },
    goTeam() { uni.redirectTo({ url: '/pages/office-manager/team/index' }) }
  }
}
</script>

<style scoped>
.manager-page { background: #f6f7fb; }
.manager-hero { min-height: 286rpx; padding: 64rpx 28rpx 34rpx; color: #fff; background: linear-gradient(135deg, #1677ff, #4b3cff 55%, #7b2cff); }
.hero-top { display: grid; grid-template-columns: 60rpx 1fr 60rpx; align-items: center; margin-bottom: 28rpx; }
.hero-title { font-size: 32rpx; font-weight: 700; text-align: center; }.hero-menu { font-size: 32rpx; }.hero-bell { color: #ff4d4f; text-align: right; }
.identity-card { display: flex; align-items: center; gap: 20rpx; }.avatar { display:flex;align-items:center;justify-content:center;width:84rpx;height:84rpx;border:4rpx solid rgba(255,255,255,.75);border-radius:50%;background:#fff;color:#4b3cff;font-size:32rpx;font-weight:800; }
.identity-main { display:flex;flex-direction:column;gap:7rpx; }.identity-title { font-size:31rpx;font-weight:700; }.identity-meta,.identity-update { font-size:22rpx;opacity:.9; }
.manager-content { padding: 24rpx 24rpx 0; }.warning-card { display:flex;justify-content:space-between;gap:16rpx;padding:20rpx;margin-bottom:20rpx;border:1rpx solid #ffd591;border-radius:16rpx;color:#ad6800;background:#fff7e6;font-size:22rpx; }
.section-heading { display:flex;align-items:center;gap:12rpx;margin:28rpx 2rpx 16rpx;font-size:30rpx;font-weight:800;color:#111827; }.heading-link { margin-left:auto; }.count-badge { padding:3rpx 12rpx;border-radius:20rpx;color:#fff;background:#ff4d4f;font-size:20rpx; }
.overview-grid { display:grid;grid-template-columns:repeat(2,1fr);gap:14rpx; }.overview-card { min-height:184rpx;padding:24rpx;border-radius:18rpx;color:#fff;box-shadow:0 8rpx 24rpx rgba(31,41,55,.12); }.overview-card.blue{background:linear-gradient(135deg,#5143ff,#1677ff)}.overview-card.indigo{background:linear-gradient(135deg,#3154dc,#2a83ff)}.overview-card.green{background:linear-gradient(135deg,#00a896,#21c7b7)}.overview-card.orange{background:linear-gradient(135deg,#ff9f0a,#ff7a00)}
.overview-label,.overview-meta{display:block;font-size:21rpx;opacity:.9}.overview-value{display:block;margin:14rpx 0 10rpx;font-size:40rpx;font-weight:800}.overview-progress{height:7rpx;border-radius:8rpx;background:rgba(255,255,255,.28);overflow:hidden}.overview-progress view{height:100%;background:#fff;border-radius:8rpx}
.todo-card { padding:0 24rpx; }.todo-row { display:flex;align-items:center;gap:18rpx;padding:23rpx 0;border-bottom:1rpx solid #eef1f6; }.todo-row:last-child{border-bottom:0}.todo-icon,.function-icon{display:flex;align-items:center;justify-content:center;color:#fff;font-weight:800}.todo-icon{width:62rpx;height:62rpx;border-radius:16rpx}.todo-main{flex:1}.todo-count{color:#ff4d4f;font-size:25rpx}.blue{background:#1677ff}.purple{background:#7b2cff}.orange{background:#ff9f0a}.green{background:#00b578}.red{background:#ff4d4f}
.risk-card { display:flex;align-items:center;gap:18rpx;padding:24rpx;border:1rpx solid #ffd6d6;border-radius:16rpx;background:#fff7f7; }.risk-icon{display:flex;align-items:center;justify-content:center;width:48rpx;height:48rpx;border-radius:50%;color:#fff;background:#ff4d4f;font-weight:800}.risk-card>view:nth-child(2){flex:1}.risk-level{color:#ff4d4f;font-size:22rpx}
.function-grid { display:grid;grid-template-columns:repeat(2,1fr);gap:14rpx;padding-bottom:20rpx; }.function-card { display:grid;grid-template-columns:58rpx 1fr;grid-template-rows:auto auto;align-items:center;column-gap:16rpx;min-height:126rpx;padding:20rpx;border:1rpx solid #e8ecf3;border-radius:16rpx;background:#fff;box-shadow:0 4rpx 14rpx rgba(75,60,255,.05);font-size:26rpx;font-weight:700}.function-icon{grid-row:1/3;width:58rpx;height:58rpx;border-radius:16rpx}.function-desc{color:#8a94a6;font-size:20rpx;font-weight:400}
</style>
